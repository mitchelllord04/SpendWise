package com.example.sprint1.model;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.Transaction;
import com.google.firebase.firestore.WriteBatch;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Singleton class used for interacting with Firestore and Firebase authentication.
 *
 * Ensures only one thread safe instance of the class is active at once.
 */
@SuppressWarnings("java:S3077") // Make SonarQube happy, class is already thread-safe
public class FirestoreHelper {

    private static volatile FirestoreHelper instance;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private static final String ERROR_MSG = "No user is currently logged in";
    private static final String USERS_COLLECTION = "users";
    private static final String EXPENSES_COLLECTION = "expenses";
    private static final String BUDGETS_COLLECTION = "budgets";
    private static final String TOTAL_SPENT = "totalSpent";
    private static final String CHATS_COLLECTION = "chats";
    private static final String MESSAGES_COLLECTION = "messages";

    private FirestoreHelper() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }


    public static FirestoreHelper getInstance() {
        if (instance == null) {
            synchronized (FirestoreHelper.class) {
                if (instance == null) {
                    instance = new FirestoreHelper();
                }
            }
        }

        return instance;
    }


    public void addExpense(Expense expense) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            throw new IllegalStateException("No user logged in");
        }

        db.collection("users")
                .document(user.getUid())
                .collection("expenses")
                .add(expense)
                .addOnSuccessListener(docRef -> {

                    expense.setExpenseId(docRef.getId());

                    if (expense.getGroupId() != null && !expense.getGroupId().isEmpty()) {

                        long normalized = DateUtils.toStartOfDay(expense.getDate());
                        Contribution contribution = new Contribution(
                                expense.getUserEmail(),
                                expense.getAmount(),
                                normalized
                        );

                        db.collection("groups")
                                .document(expense.getGroupId())
                                .update("contributions", com.google.firebase.firestore.FieldValue.arrayUnion(contribution))
                                .addOnSuccessListener(aVoid -> {

                                    db.collection("groups")
                                            .document(expense.getGroupId())
                                            .get()
                                            .addOnSuccessListener(snapshot -> {
                                                Group group = snapshot.toObject(Group.class);
                                                if (group == null) {
                                                    return;
                                                }

                                                double total = 0;
                                                if (group.getContributions() != null) {
                                                    for (Contribution c : group.getContributions()) {
                                                        total += c.getAmount();
                                                    }
                                                }

                                                GroupStatus newStatus =
                                                        (total >= group.getGoalAmount())
                                                                ? GroupStatus.COMPLETED
                                                                : GroupStatus.IN_PROGRESS;

                                                snapshot.getReference().update("status", newStatus);
                                            });
                                })
                                .addOnFailureListener(e -> Log.e("GROUP", "Failed to add contribution", e));
                    }
                })
                .addOnFailureListener(e -> Log.e("EXPENSE", "Failed to add expense", e));
    }


    public void getUserExpenses(Consumer<List<Expense>> onSuccess, Consumer<Exception> onFailure) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        System.out.println(user.getUid());

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(EXPENSES_COLLECTION)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Expense> expenses = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        Expense e = doc.toObject(Expense.class);
                        e.setExpenseId(doc.getId());
                        expenses.add(e);
                    }
                    onSuccess.accept(expenses);
                })
                .addOnFailureListener(onFailure::accept);
    }

    public void deleteExpense(String expenseId) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            throw new IllegalStateException(ERROR_MSG);
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(EXPENSES_COLLECTION)
                .document(expenseId)
                .delete()
                .addOnSuccessListener(
                        aVoid -> logSuccess("Expense deleted successfully")
                )
                .addOnFailureListener(e -> logFailure("Error deleting expense"));
    }

    public void addToTotal(double amount) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            throw new IllegalStateException(ERROR_MSG);
        }

        DocumentReference userRef = db.collection(USERS_COLLECTION).document(user.getUid());

        db.runTransaction((Transaction.Function<Void>) transaction -> {
            DocumentSnapshot snapshot = transaction.get(userRef);

            double currentTotal = 0.0;
            if (snapshot.exists() && snapshot.contains(TOTAL_SPENT)) {
                Double val = snapshot.getDouble(TOTAL_SPENT);
                if (val != null) {
                    currentTotal = val;
                }
            }


            transaction.set(userRef,
                    Collections.singletonMap(TOTAL_SPENT, currentTotal + amount),
                    SetOptions.merge()
            );

            return null;
        }).addOnSuccessListener(aVoid -> logSuccess("Total updated"))
        .addOnFailureListener(e -> logFailure("Failed to update total"));
    }

    public void getTotalSpent(Consumer<Double> onSuccess, Consumer<Exception> onFailure) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists() && snapshot.contains(TOTAL_SPENT)) {
                        Double total = snapshot.getDouble(TOTAL_SPENT);
                        if (total != null) {
                            onSuccess.accept(total);
                        } else {
                            onSuccess.accept(0.0);
                        }
                    } else {
                        onSuccess.accept(0.0);
                    }
                })
                .addOnFailureListener(onFailure::accept);
    }

    public void addBudget(Budget budget) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();


        if (user == null) {
            throw new IllegalStateException(ERROR_MSG);
        }


        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(BUDGETS_COLLECTION)
                .add(budget)
                .addOnSuccessListener(docRef -> budget.setBudgetId(docRef.getId()))
                .addOnFailureListener(e -> logFailure("Error adding budget"));
    }

    public void getUserBudgets(Consumer<List<Budget>> onSuccess, Consumer<Exception> onFailure) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(BUDGETS_COLLECTION)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Budget> budgets = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        try {
                            Budget b = doc.toObject(Budget.class);
                            b.setBudgetId(doc.getId());
                            budgets.add(b);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    onSuccess.accept(budgets);
                })
                .addOnFailureListener(onFailure::accept);
    }

    public void deleteBudget(String budgetId) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            throw new IllegalStateException(ERROR_MSG);
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(BUDGETS_COLLECTION)
                .document(budgetId)
                .delete()
                .addOnSuccessListener(
                        aVoid -> logSuccess("Budget deleted successfully")
                )
                .addOnFailureListener(e -> logFailure("Error deleting Budget"));
    }


    public void updateBudget(Budget budget) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();


        if (user == null) {
            throw new IllegalStateException(ERROR_MSG);
        }


        if (budget.getBudgetId() == null || budget.getBudgetId().isEmpty()) {
            logFailure("Cannot update budget: missing budget ID");
            return;
        }


        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(BUDGETS_COLLECTION)
                .document(budget.getBudgetId())
                .set(budget)
                .addOnSuccessListener(
                        aVoid -> logSuccess("Budget updated successfully")
                )
                .addOnFailureListener(e -> logFailure("Error updating budget"));
    }

    public Task<List<Expense>> getUserExpensesByCategory(Category category) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            throw new IllegalStateException(ERROR_MSG);
        }

        // Since the category is stored as a String in Firestore, we query using its name
        return db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(EXPENSES_COLLECTION)
                .whereEqualTo("category", category.name())
                .get()
                .continueWith(task -> {
                    List<Expense> expenses = new ArrayList<>();
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Expense expense = doc.toObject(Expense.class);
                            expense.setExpenseId(doc.getId());

                            String categoryValue = (String) doc.get("category");

                            if (category.name().equals(categoryValue)) {
                                expenses.add(expense);
                            }

                        }
                    }
                    return expenses;
                });
    }

    /**
     * Fetch the group name from Firestore using the group ID
     *
     *
     */
    public void getGroupName(String groupId, Consumer<String> onSuccess, Consumer<Exception> onFailure) {
        db.collection("groups")
                .document(groupId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String name = snapshot.getString("name");
                        if (name != null) {
                            onSuccess.accept(name);
                        } else {
                            onSuccess.accept("Unknown Group");
                        }
                    } else {
                        onSuccess.accept("Unknown Group");
                    }
                })
                .addOnFailureListener(e -> onFailure.accept(e));
    }

    public void getMembersForGroup(String groupId, Consumer<List<Membership>> onSuccess) {

        db.collection("memberships")
                .whereEqualTo("groupId", groupId)
                .addSnapshotListener((snapshot, e) -> {
                    if (snapshot == null) {
                        onSuccess.accept(Collections.emptyList());
                        return;
                    }

                    List<Membership> members = new ArrayList<>();

                    long now = AppClockImpl
                            .getInstance(auth.getApp().getApplicationContext())
                            .getCurrentDate()
                            .getTimeInMillis();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Membership m = doc.toObject(Membership.class);

                        if (now > m.getEndDate()) {
                            m = getSimulatedNextPeriod(m, now);
                        }

                        members.add(m);
                    }

                    onSuccess.accept(members);
                });
    }

    private void resetMembershipPeriod(Membership m) {
        m.setContribution(0.0);

        Calendar start = AppClockImpl
                .getInstance(auth.getApp().getApplicationContext())
                .getCurrentDate();

        m.setStartDate(start.getTimeInMillis());

        if (m.getFrequency() == Frequency.WEEKLY) {
            start.add(Calendar.DAY_OF_YEAR, 7);
        } else { // MONTHLY
            start.set(Calendar.DAY_OF_MONTH, start.getActualMaximum(Calendar.DAY_OF_MONTH));
        }

        m.setEndDate(start.getTimeInMillis());
    }

    private Membership getSimulatedNextPeriod(Membership m, long now) {
        Membership simulated = new Membership(m); // copy so Firestore isn't overwritten

        Calendar start = Calendar.getInstance();
        start.setTimeInMillis(simulated.getStartDate());

        while (now > simulated.getEndDate()) {

            simulated.setContribution(0.0);

            if (simulated.getFrequency() == Frequency.WEEKLY) {
                start.add(Calendar.DAY_OF_YEAR, 7);
            } else {
                start.add(Calendar.MONTH, 1);
            }

            long normalized = DateUtils.toStartOfDay(start.getTimeInMillis());

            simulated.setStartDate(normalized);
            simulated.setEndDate(
                    simulated.getFrequency() == Frequency.WEEKLY
                            ? normalized + (7L * 24 * 60 * 60 * 1000)
                            : normalized
            );
        }

        return simulated;
    }

    private void getUserUidByEmail(String email, Consumer<String> onSuccess, Consumer<Exception> onFailure) {
        db.collection("users")
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .addOnSuccessListener(snap -> {
                    if (snap.isEmpty()) {
                        onFailure.accept(new Exception("No user with email: " + email));
                    } else {
                        onSuccess.accept(snap.getDocuments().get(0).getId());
                    }
                })
                .addOnFailureListener(onFailure::accept);
    }

    /**
     * Retrieve the group ID from a group created by the given sender email.
     * Used as a fallback when invitation documents are missing the groupId field.
     *
     */
    public void getGroupId(String sendEmail, Consumer<String> onSuccess, Consumer<Exception> onFailure) {
        db.collection("groups")
                .whereEqualTo("creatorEmail", sendEmail)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        String groupId = querySnapshot.getDocuments().get(0).getId();
                        onSuccess.accept(groupId);
                    } else {
                        onFailure.accept(new Exception("No group found for sender: " + sendEmail));
                    }
                })
                .addOnFailureListener(e -> onFailure.accept(e));
    }

    public void createGroup(Group group, Consumer<String> onSuccess, Consumer<Exception> onFailure) {
        DocumentReference ref = db.collection("groups").document();
        group.setId(ref.getId());

        long simulatedStart = DateUtils.toStartOfDay(
                AppClockImpl
                        .getInstance(auth.getApp().getApplicationContext())
                        .getCurrentDate()
                        .getTimeInMillis()
        );

        group.setDateCreated(simulatedStart);

        ref.set(group)
                .addOnSuccessListener(aVoid -> {

                    // Add creator to memberships
                    Membership membership = new Membership(
                            ref.getId(),
                            group.getCreatorEmail(),
                            group.getFrequency(),
                            simulatedStart
                    );

                    db.collection("memberships")
                            .add(membership)
                            .addOnSuccessListener(memberDoc -> {
                                Log.d("FirestoreHelper", "Membership created!");
                                onSuccess.accept(ref.getId());
                            })
                            .addOnFailureListener(onFailure::accept);
                })
                .addOnFailureListener(onFailure::accept);
    }

    public void getGroup(String groupId, Consumer<Group> onSuccess) {
        db.collection("groups")
                .document(groupId)
                .addSnapshotListener((snapshot, error) -> {
                    if (snapshot != null && snapshot.exists()) {
                        Group g = snapshot.toObject(Group.class);
                        onSuccess.accept(g);
                    }
                });
    }

    public void deleteGroup(String groupId, Runnable onSuccess, Consumer<Exception> onFailure) {

        // delete memberships
        db.collection("memberships")
                .whereEqualTo("groupId", groupId)
                .get()
                .addOnSuccessListener(members -> {
                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot d : members.getDocuments()) {
                        batch.delete(d.getReference());
                    }

                    // delete invitations
                    db.collection("invitations")
                            .whereEqualTo("groupId", groupId)
                            .get()
                            .addOnSuccessListener(invites -> {
                                for (DocumentSnapshot d : invites.getDocuments()) {
                                    batch.delete(d.getReference());
                                }

                                // delete group
                                batch.delete(db.collection("groups").document(groupId));

                                batch.commit()
                                        .addOnSuccessListener(aVoid -> onSuccess.run())
                                        .addOnFailureListener(onFailure::accept);
                            });
                });
    }

    public void sendInvitation(Invitation invite,
                               Consumer<Void> onSuccess,
                               Consumer<Exception> onFailure) {

        // First check if user is already a member of the group
        db.collection("memberships")
                .whereEqualTo("groupId", invite.getGroupId())
                .whereEqualTo("userEmail", invite.getReceiverEmail())
                .get()
                .addOnSuccessListener(memberSnap -> {

                    if (!memberSnap.isEmpty()) {
                        onFailure.accept(new Exception("AlreadyMember"));
                        return;
                    }

                    db.collection("invitations")
                            .whereEqualTo("groupId", invite.getGroupId())
                            .whereEqualTo("receiverEmail", invite.getReceiverEmail())
                            .get()
                            .addOnSuccessListener(inviteSnap -> {

                                if (!inviteSnap.isEmpty()) {
                                    onFailure.accept(new Exception("DuplicateInvitation"));
                                    return;
                                }

                                // Safe to send invite
                                db.collection("invitations")
                                        .add(invite)
                                        .addOnSuccessListener(doc -> onSuccess.accept(null))
                                        .addOnFailureListener(onFailure::accept);
                            })
                            .addOnFailureListener(onFailure::accept);
                })
                .addOnFailureListener(onFailure::accept);
    }

    public void getInvitationsForUser(String email, Consumer<List<Invitation>> onSuccess) {

        db.collection("invitations")
                .whereEqualTo("receiverEmail", email)
                .addSnapshotListener((snapshot, e) -> {
                    if (snapshot == null) {
                        onSuccess.accept(Collections.emptyList());
                        return;
                    }

                    List<Invitation> list = new ArrayList<>();
                    for (DocumentSnapshot d : snapshot.getDocuments()) {
                        Invitation invite = d.toObject(Invitation.class);
                        invite.setId(d.getId());
                        list.add(invite);
                    }

                    onSuccess.accept(list);
                });
    }

    public void acceptInvitation(String invitationId, String groupId, String userEmail,
                                 Runnable onSuccess, Consumer<Exception> onFailure) {

        // Fetch group first to determine frequency
        db.collection("groups")
                .document(groupId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (!snapshot.exists()) {
                        onFailure.accept(new Exception("Group does not exist"));
                        return;
                    }

                    Group group = snapshot.toObject(Group.class);

                    if (group == null || group.getFrequency() == null) {
                        onFailure.accept(new Exception("Group frequency missing"));
                        return;
                    }

                    long simulatedStart = AppClockImpl
                            .getInstance(auth.getApp().getApplicationContext())
                            .getCurrentDate()
                            .getTimeInMillis();

                    Membership membership = new Membership(
                            groupId,
                            userEmail,
                            group.getFrequency(),
                            simulatedStart
                    );

                    db.collection("memberships")
                            .add(membership)
                            .addOnSuccessListener(doc -> {
                                db.collection("invitations")
                                        .document(invitationId)
                                        .delete()
                                        .addOnSuccessListener(aVoid -> onSuccess.run())
                                        .addOnFailureListener(onFailure::accept);
                            })
                            .addOnFailureListener(onFailure::accept);
                })
                .addOnFailureListener(onFailure::accept);
    }

    public void declineInvitation(String invitationId,
                                  Runnable onSuccess,
                                  Consumer<Exception> onFailure) {

        db.collection("invitations")
                .document(invitationId)
                .delete()
                .addOnSuccessListener(aVoid -> onSuccess.run())
                .addOnFailureListener(onFailure::accept);
    }

    public void getGroupsForUser(String email,
                                 Consumer<List<Group>> onSuccess) {

        db.collection("memberships")
                .whereEqualTo("userEmail", email)
                .addSnapshotListener((membershipSnap, err) -> {

                    if (membershipSnap == null || membershipSnap.isEmpty()) {
                        onSuccess.accept(Collections.emptyList());
                        return;
                    }

                    List<String> groupIds = new ArrayList<>();
                    for (DocumentSnapshot doc : membershipSnap.getDocuments()) {
                        Membership m = doc.toObject(Membership.class);
                        groupIds.add(m.getGroupId());
                    }

                    db.collection("groups")
                            .whereIn("id", groupIds)
                            .get()
                            .addOnSuccessListener(groupSnap -> {
                                List<Group> groups = new ArrayList<>();
                                for (DocumentSnapshot d : groupSnap.getDocuments()) {
                                    groups.add(d.toObject(Group.class));
                                }
                                onSuccess.accept(groups);
                            });
                });
    }


    /**
     * Log Firestore success
     *
     * @param msg The message to be logged
     */
    private void logSuccess(String msg) {
        Log.d("FirestoreHelper", msg);
    }

    /**
     * Log Firestore failure
     *
     * @param msg The message to be logged
     */
    private void logFailure(String msg) {
        Log.w("FirestoreHelper", msg);
    }

    public void createChat(String title,
                           Consumer<String> onSuccess,
                           Consumer<Exception> onFailure) {

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        DocumentReference chatRef = db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(CHATS_COLLECTION)
                .document();

        String chatId = chatRef.getId();

        Chat chat = new Chat(chatId, title);
        chat.setCreatedAt(Timestamp.now());
        chat.setLastUpdated(Timestamp.now());

        chatRef.set(chat)
                .addOnSuccessListener(aVoid -> onSuccess.accept(chatId))
                .addOnFailureListener(onFailure::accept);
    }

    public void saveChatMessage(String chatId,
                                ChatMessage message,
                                Runnable onSuccess,
                                Consumer<Exception> onFailure) {

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(CHATS_COLLECTION)
                .document(chatId)
                .collection(MESSAGES_COLLECTION)
                .add(message)
                .addOnSuccessListener(docRef -> onSuccess.run())
                .addOnFailureListener(onFailure::accept);
    }

    public void getAllChats(Consumer<List<Chat>> onSuccess,
                            Consumer<Exception> onFailure) {

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(CHATS_COLLECTION)
                .orderBy("lastUpdated")
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Chat> chats = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Chat c = doc.toObject(Chat.class);
                        chats.add(c);
                    }
                    onSuccess.accept(chats);
                })
                .addOnFailureListener(onFailure::accept);
    }

    public void getChatMessages(String chatId,
                                Consumer<List<ChatMessage>> onSuccess,
                                Consumer<Exception> onFailure) {

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(CHATS_COLLECTION)
                .document(chatId)
                .collection(MESSAGES_COLLECTION)
                .orderBy("timestamp")
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<ChatMessage> messages = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        ChatMessage msg = doc.toObject(ChatMessage.class);
                        messages.add(msg);
                    }
                    onSuccess.accept(messages);
                })
                .addOnFailureListener(onFailure::accept);
    }

    public void updateChatSummary(String chatId, String summary,
                                  Runnable onSuccess, Consumer<Exception> onFailure) {

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(CHATS_COLLECTION)
                .document(chatId)
                .update("summary", summary, "lastUpdated", Timestamp.now())
                .addOnSuccessListener(v -> onSuccess.run())
                .addOnFailureListener(onFailure::accept);
    }

    public void getChatSummary(String chatId,
                               Consumer<String> onSuccess,
                               Consumer<Exception> onFailure) {

        if (chatId == null || chatId.trim().isEmpty()) {
            onFailure.accept(new IllegalArgumentException("chatId is null"));
            return;
        }

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(CHATS_COLLECTION)
                .document(chatId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String summary = snapshot.getString("summary");
                        onSuccess.accept(summary);
                    } else {
                        onSuccess.accept(null);
                    }
                })
                .addOnFailureListener(onFailure::accept);
    }

    public void updateReferencedChats(String chatId, List<String> refs,
                                      Runnable onSuccess, Consumer<Exception> onFailure) {

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(CHATS_COLLECTION)
                .document(chatId)
                .update("referencedChatIds", refs)
                .addOnSuccessListener(aVoid -> onSuccess.run())
                .addOnFailureListener(onFailure::accept);
    }

    public void getReferencedChatIds(String chatId,
                                     Consumer<List<String>> onSuccess,
                                     Consumer<Exception> onFailure) {

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onFailure.accept(new IllegalStateException(ERROR_MSG));
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .collection(CHATS_COLLECTION)
                .document(chatId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        List<String> ids =
                                (List<String>) snapshot.get("referencedChatIds");
                        if (ids == null) ids = new ArrayList<>();
                        onSuccess.accept(ids);
                    } else {
                        onSuccess.accept(new ArrayList<>());
                    }
                })
                .addOnFailureListener(onFailure::accept);
    }

    public void listenLatestExpense(String uid, EventListener<QuerySnapshot> listener) {
        db.collection("users").document(uid)
                .collection("expenses")
                .orderBy("date", Query.Direction.DESCENDING)
                .limit(1)
                .addSnapshotListener(listener);
    }

    public String getUid() {
        return auth.getCurrentUser() == null ? null : auth.getCurrentUser().getUid();
    }


    public Context getAppContext() {
        return FirebaseApp.getInstance().getApplicationContext();
    }

    public void saveProfilePicture(String base64, Runnable onSuccess) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .set(
                        Collections.singletonMap("profilePicBase64", base64),
                        SetOptions.merge()
                )
                .addOnSuccessListener(v -> onSuccess.run());
    }

    public void getProfilePicture(Consumer<String> onResult) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            onResult.accept(null);
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .get()
                .addOnSuccessListener(snapshot ->
                        onResult.accept(snapshot.getString("profilePicBase64"))
                );
    }
}
