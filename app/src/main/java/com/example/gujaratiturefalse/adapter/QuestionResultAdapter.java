package com.example.gujaratiturefalse.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gujaratiturefalse.R;

import java.util.List;
import java.util.Map;

public class QuestionResultAdapter extends RecyclerView.Adapter<QuestionResultAdapter.ViewHolder> {

    private final List<Map<String, Object>> historyList;

    public QuestionResultAdapter(List<Map<String, Object>> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_question_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> data = historyList.get(position);

        String question = data.containsKey("question") ? (String) data.get("question") : "Unknown Question";

        boolean isCorrect = false;
        if (data.containsKey("isCorrect")) {
            Object val = data.get("isCorrect");
            if (val instanceof Boolean) {
                isCorrect = (Boolean) val;
            }
        }

        // Handling Boolean/String variations for answer fields
        boolean userAnswer = true;
        Object userAnswerObj = data.get("userAnswer");
        if (userAnswerObj instanceof Boolean) {
            userAnswer = (Boolean) userAnswerObj;
        }

        boolean correctAnswer = true;
        Object correctAnswerObj = data.get("correctAnswer");
        if (correctAnswerObj instanceof Boolean) {
            correctAnswer = (Boolean) correctAnswerObj;
        }

        holder.tvQuestionNumber.setText("Q" + (position + 1) + ".");
        holder.tvQuestionText.setText(question);

        // Status Icon
        if (isCorrect) {
            holder.ivStatus.setImageResource(R.drawable.ic_true);
            holder.ivStatus.setColorFilter(
                    androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), R.color.game_success)); // Green
        } else {
            holder.ivStatus.setImageResource(android.R.drawable.ic_delete);
            holder.ivStatus.setColorFilter(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(),
                    R.color.red_error_light)); // Red
        }

        // Answers
        holder.tvUserAnswer.setText(userAnswer ? "True" : "False");
        holder.tvUserAnswer.setTextColor(isCorrect
                ? androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), R.color.game_success)
                : androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), R.color.red_error_light));

        holder.tvCorrectAnswer.setText(correctAnswer ? "True" : "False");
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestionNumber, tvQuestionText, tvUserAnswer, tvCorrectAnswer;
        ImageView ivStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            tvQuestionText = itemView.findViewById(R.id.tvQuestionText);
            tvUserAnswer = itemView.findViewById(R.id.tvUserAnswer);
            tvCorrectAnswer = itemView.findViewById(R.id.tvCorrectAnswer);
            ivStatus = itemView.findViewById(R.id.ivStatus);
        }
    }
}
