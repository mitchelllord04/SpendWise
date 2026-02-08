package com.example.sprint1.view;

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
import com.example.sprint1.model.Validation;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private List<Expense> expenseList;
    private SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");

    public ExpenseAdapter(List<Expense> expenseList) {
        this.expenseList = expenseList;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expenselog,
                parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.title.setText(expense.getName());
        holder.amount.setText(String.format("$%.2f", expense.getAmount()));
        holder.category.setText(expense.getCategory().name());
        String description = expense.getDescription();
        holder.notes.setText((description.isEmpty()) ? "No description" : description);

        holder.delete.setOnClickListener(d -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && pos < expenseList.size()) {
                Expense toDelete = expenseList.get(pos);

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

                FirestoreHelper.getInstance().deleteExpense(toDelete.getExpenseId());
                expenseList.remove(pos);
                notifyItemRemoved(pos);
                Toast.makeText(holder.itemView.getContext(), "Expense successfully removed",
                        Toast.LENGTH_SHORT).show();
            }
        });

        String formattedDate = sdf.format(new Date(expense.getDate()));
        holder.startDate.setText(formattedDate);
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public void addExpense(Expense expense) {
        expenseList.add(expense);
        Collections.sort(expenseList, (b1, b2) -> Long.compare(b2.getDate(), b1.getDate()));
        notifyDataSetChanged();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView amount;
        TextView category;
        TextView startDate;
        TextView notes;
        TextView delete;



        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.expense_item_title);
            amount = itemView.findViewById(R.id.expense_item_amount);
            category = itemView.findViewById(R.id.expense_item_category);
            startDate = itemView.findViewById(R.id.expense_item_date);
            notes = itemView.findViewById(R.id.expense_item_notes);

            delete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
