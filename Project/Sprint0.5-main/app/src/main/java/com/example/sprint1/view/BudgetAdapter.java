package com.example.sprint1.view;

import android.graphics.Typeface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprint1.R;
import com.example.sprint1.model.Budget;
import com.example.sprint1.model.BudgetResetManager;
import com.example.sprint1.model.Expense;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.model.Frequency;
import com.example.sprint1.model.Status;
import com.example.sprint1.model.Validation;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {

    private List<Budget> budgetList;
    private SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
    private OnBudgetClickListener listener;


    public interface OnBudgetClickListener {
        void onBudgetClick(Budget budget);
    }

    public void setOnBudgetClickListener(OnBudgetClickListener listener) {
        this.listener = listener;
    }

    public BudgetAdapter(List<Budget> budgetList) {
        this.budgetList = budgetList;
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_budget,
                parent, false);
        return new BudgetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        Budget budget = budgetList.get(position);
        holder.title.setText(budget.getName());

        double originalAmount = budget.getOriginalAmount();
        if (originalAmount == 0.0) {
            originalAmount = budget.getAmount();
        }

        if (originalAmount != budget.getAmount()) {
            holder.amount.setText(String.format("$%.2f / $%.2f",
                    budget.getAmount(), originalAmount));
        } else {
            holder.amount.setText(String.format("$%.2f", budget.getAmount()));
        }

        holder.amount.setText(String.format("$%.2f", budget.getAmount()));
        holder.category.setText(budget.getCategory().name());
        holder.frequency.setText(budget.getFrequency().name());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBudgetClick(budget);
            }
        });

        holder.delete.setOnClickListener(d -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && pos < budgetList.size()) {
                Budget toDelete = budgetList.get(pos);

                FirestoreHelper.getInstance().getUserBudgets(budgets -> {
                    BudgetResetManager.checkAndResetBudgets(budgets);

                    for (Budget b : budgets) {
                        if (b.getCategory() == toDelete.getCategory() && Validation.dateIsOnOrAfter(toDelete.getDateAsCalendar(), b.getDateAsCalendar())) {
                            b.subtractExpenseAmount(toDelete.getAmount());
                            FirestoreHelper.getInstance().updateBudget(b);
                            break;
                        }
                    }

                }, e -> Log.e("Budget", "Failed to get budgets", e));

                FirestoreHelper.getInstance().deleteBudget(toDelete.getBudgetId());
                budgetList.remove(pos);
                notifyItemRemoved(pos);
                Toast.makeText(holder.itemView.getContext(), "Budget successfully removed",
                        Toast.LENGTH_SHORT).show();
            }
        });

        String formattedDate = sdf.format(new Date(budget.getDate()));
        holder.startDate.setText(formattedDate);

        FirestoreHelper.getInstance().getUserExpensesByCategory(budget.getCategory())
                .addOnSuccessListener(expenses -> {

                    int color = getBudgetStatusColor(budget, expenses);
                    holder.title.setTextColor(color);
                    // Update the color based on the fetched expenses
                })
                .addOnFailureListener(e -> holder.title.setTextColor(getBudgetStatusColor(budget, null)));
        holder.title.setTypeface(holder.title.getTypeface(), Typeface.BOLD); // Set bold
    }

    @Override
    public int getItemCount() {
        return budgetList.size();
    }

    public void addBudget(Budget budget) {
        budgetList.add(budget);
        Collections.sort(budgetList, (b1, b2) -> Long.compare(b2.getDate(), b1.getDate()));
        notifyDataSetChanged();
    }

    // Get status color
    public int getBudgetStatusColor(Budget budget, List<Expense> expenses) {
        if (budget == null) {
            return Status.INCOMPLETE.color;
        }

        Calendar startCal = toStartOfDay(fromDate(budget.getDate()));
        Calendar endCal = toEndOfDay(fromDate(budget.getDate()));

        if (!adjustEndDate(endCal, budget.getFrequency())) {
            return Status.INCOMPLETE.color;
        }

        boolean isExpired = Calendar.getInstance().after(endCal);
        double totalSpend = calculateTotalSpend(budget, expenses, startCal, endCal);

        return determineBudgetStatus(isExpired, totalSpend, budget.getAmount(), expenses);
    }

    // Get calendar object from date as a long
    private Calendar fromDate(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(timestamp));
        return cal;
    }

    // Calculate total spend this period
    private double calculateTotalSpend(Budget budget, List<Expense> expenses,
                                       Calendar startCal, Calendar endCal) {
        if (expenses == null || expenses.isEmpty()) {
            return 0;
        }

        long start = startCal.getTimeInMillis();
        long end = endCal.getTimeInMillis();
        double total = 0;

        for (Expense e : expenses) {
            if (validateExpense(e, budget, start, end)) {
                total += e.getAmount();
            }
        }

        return total;
    }

    // Ensure expense has the same category and is within the current period
    private boolean validateExpense(Expense e, Budget b, long start, long end) {
        boolean sameCategory = e.getCategory().name().equalsIgnoreCase(b.getCategory().name());
        long time = e.getDate();
        return sameCategory && time >= start && time <= end;
    }

    private int determineBudgetStatus(boolean isExpired, double totalSpend,
                                      double budgetedAmount, List<Expense> expenses) {
        if (expenses == null || expenses.isEmpty()) {
            return isExpired ? Status.INCOMPLETE.color : Status.IN_PROGRESS.color;
        }

        if (isExpired) {
            return (totalSpend == 0 || totalSpend > budgetedAmount)
                    ? Status.INCOMPLETE.color
                    : Status.COMPLETED.color;
        }

        return (totalSpend > budgetedAmount)
                ? Status.INCOMPLETE.color
                : Status.IN_PROGRESS.color;
    }

    private boolean adjustEndDate(Calendar endCal, Frequency frequency) {
        switch (frequency) {
        case DAILY:
            break;
        case WEEKLY:
            endCal.add(Calendar.DAY_OF_MONTH, 6);
            break;
        case MONTHLY:
            endCal.add(Calendar.MONTH, 1);
            endCal.add(Calendar.DAY_OF_MONTH, -1);
            break;
        case YEARLY:
            endCal.add(Calendar.YEAR, 1);
            endCal.add(Calendar.DAY_OF_MONTH, -1);
            break;
        default:
            return false;
        }
        return true;
    }


    private Calendar toStartOfDay(Calendar cal) {
        Calendar start = (Calendar) cal.clone();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        return start;
    }

    private Calendar toEndOfDay(Calendar cal) {
        Calendar end = (Calendar) cal.clone();
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        end.set(Calendar.MILLISECOND, 999);
        return end;
    }

    static class BudgetViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView amount;
        TextView category;
        TextView frequency;
        TextView startDate;
        TextView progressText;
        TextView delete;

        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.budget_item_title);
            amount = itemView.findViewById(R.id.budget_item_amount);
            category = itemView.findViewById(R.id.budget_item_category);
            frequency = itemView.findViewById(R.id.budget_item_frequency);
            startDate = itemView.findViewById(R.id.budget_item_startdate);

            delete = itemView.findViewById(R.id.btn_delete);
        }
    }
}



