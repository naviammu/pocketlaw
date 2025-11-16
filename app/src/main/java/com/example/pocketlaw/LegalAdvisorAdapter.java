//package com.example.pocketlaw;
//
//import android.content.Intent;
//import android.net.Uri;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.firestore.FieldValue;
//import com.google.firebase.firestore.FirebaseFirestore;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//public class LegalAdvisorAdapter extends RecyclerView.Adapter<LegalAdvisorAdapter.ViewHolder> {
//
//    public interface OnAdvisorClickListener {
//        void onAdvisorClick(LegalAdvisor advisor);
//    }
//
//    private List<LegalAdvisor> advisorList;
//    private OnAdvisorClickListener listener;
//
//    public LegalAdvisorAdapter(List<LegalAdvisor> advisorList, OnAdvisorClickListener listener) {
//        this.advisorList = advisorList;
//        this.listener = listener;
//    }
//
//    @NonNull
//    @Override
//    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(parent.getContext())
//                .inflate(R.layout.item_legal_advisor, parent, false);
//        return new ViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//        LegalAdvisor advisor = advisorList.get(position);
//
//        // Make sure advisorId is correctly set from Firestore userId or docId
//        String advisorId = advisor.getUserId();
//        if (advisorId == null || advisorId.isEmpty()) {
//            Toast.makeText(holder.itemView.getContext(),
//                    "Advisor ID not available for " + advisor.getFullName(),
//                    Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // Display basic info
//        holder.fullName.setText(advisor.getFullName());
//        holder.specialization.setText(advisor.getSpecialization());
//        holder.phone.setText(advisor.getPhone());
//        holder.experience.setText(advisor.getExperience() + " years");
//
//        // Click entire card → open advisor detail
//        holder.itemView.setOnClickListener(v -> listener.onAdvisorClick(advisor));
//
//        // Message button → open 1:1 chat with this advisor
//        holder.messageButton.setOnClickListener(v -> {
//            String advisorName = advisor.getFullName();
//            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
//
//            // Generate unique chatId for this user-advisor pair
//            String chatId = userId.compareTo(advisorId) < 0 ? userId + "_" + advisorId
//                    : advisorId + "_" + userId;
//
//            FirebaseFirestore db = FirebaseFirestore.getInstance();
//
//            // Ensure chat exists in "chats" collection
//            db.collection("chats").document(chatId).get()
//                    .addOnSuccessListener(doc -> {
//                        if (!doc.exists()) {
//                            Map<String, Object> chatData = new HashMap<>();
//                            chatData.put("userId", userId);
//                            chatData.put("advisorId", advisorId);
//                            chatData.put("lastMessage", "");
//                            chatData.put("lastTimestamp", FieldValue.serverTimestamp());
//
//                            db.collection("chats").document(chatId).set(chatData);
//                        }
//
//                        // Ensure chat summary exists
//                        db.collection("chat_summaries").document(chatId).get()
//                                .addOnSuccessListener(summaryDoc -> {
//                                    if (!summaryDoc.exists()) {
//                                        Map<String, Object> summary = new HashMap<>();
//                                        summary.put("chatId", chatId);
//                                        summary.put("participants", List.of(userId, advisorId));
//                                        summary.put("otherDisplayName", advisorName);
//                                        summary.put("lastMessagePreview", "");
//                                        summary.put("lastTimestamp", FieldValue.serverTimestamp());
//                                        db.collection("chat_summaries").document(chatId).set(summary);
//                                    }
//
//                                    // Open ChatActivity
//                                    Intent intent = new Intent(v.getContext(), ChatActivity.class);
//                                    intent.putExtra("chatId", chatId);
//                                    intent.putExtra("otherDisplayName", advisorName);
//                                    v.getContext().startActivity(intent);
//                                });
//                    });
//        });
//
//        // Call button → open dialer
//        holder.callButton.setOnClickListener(v -> {
//            Intent intent = new Intent(Intent.ACTION_DIAL);
//            intent.setData(Uri.parse("tel:" + advisor.getPhone()));
//            v.getContext().startActivity(intent);
//        });
//    }
//
//    @Override
//    public int getItemCount() {
//        return advisorList.size();
//    }
//
//    static class ViewHolder extends RecyclerView.ViewHolder {
//        TextView fullName, specialization, phone, experience;
//        Button messageButton, callButton;
//
//        public ViewHolder(@NonNull View itemView) {
//            super(itemView);
//            fullName = itemView.findViewById(R.id.textFullName);
//            specialization = itemView.findViewById(R.id.textSpecialization);
//            phone = itemView.findViewById(R.id.textPhone);
//            experience = itemView.findViewById(R.id.textExperience);
//            messageButton = itemView.findViewById(R.id.buttonMessage);
//            callButton = itemView.findViewById(R.id.buttonCall);
//        }
//    }
//}

package com.example.pocketlaw;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LegalAdvisorAdapter extends RecyclerView.Adapter<LegalAdvisorAdapter.ViewHolder> {

    public interface OnAdvisorClickListener {
        void onAdvisorClick(LegalAdvisor advisor);
    }

    private List<LegalAdvisor> advisorList;
    private OnAdvisorClickListener listener;

    public LegalAdvisorAdapter(List<LegalAdvisor> advisorList, OnAdvisorClickListener listener) {
        this.advisorList = advisorList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_legal_advisor, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LegalAdvisor advisor = advisorList.get(position);

        // Display info
        holder.fullName.setText(advisor.getFullName());
        holder.specialization.setText(advisor.getSpecialization());
        holder.phone.setText(advisor.getPhone());
        holder.experience.setText(advisor.getExperience() + " years");

        // Card click → open detail
        holder.itemView.setOnClickListener(v -> listener.onAdvisorClick(advisor));

        // Message button click → open ChatActivity
        holder.messageButton.setOnClickListener(v -> {
            final String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

            // Ensure advisorId is final for lambda
            String tempAdvisorId = advisor.getUserId();
            if (tempAdvisorId == null || tempAdvisorId.isEmpty()) {
                tempAdvisorId = advisor.getBarCouncilNumber(); // fallback unique ID
                if (tempAdvisorId == null || tempAdvisorId.isEmpty()) {
                    Toast.makeText(v.getContext(), "Cannot determine advisor ID", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            final String advisorId = tempAdvisorId;
            final String advisorName = advisor.getFullName();

            final String chatId = userId.compareTo(advisorId) < 0 ? userId + "_" + advisorId : advisorId + "_" + userId;

            FirebaseFirestore db = FirebaseFirestore.getInstance();

            // Ensure chat document exists
            db.collection("chats").document(chatId).get()
                    .addOnSuccessListener(doc -> {
                        if (!doc.exists()) {
                            Map<String, Object> chatData = new HashMap<>();
                            chatData.put("lastMessage", "");
                            chatData.put("lastTimestamp", FieldValue.serverTimestamp());
                            chatData.put("participants", List.of(userId, advisorId));
                            db.collection("chats").document(chatId).set(chatData);
                        }

                        // Ensure chat summary exists
                        db.collection("chat_summaries").document(chatId).get()
                                .addOnSuccessListener(summaryDoc -> {
                                    if (!summaryDoc.exists()) {
                                        Map<String, Object> summary = new HashMap<>();
                                        summary.put("chatId", chatId);
                                        summary.put("participants", List.of(userId, advisorId));
                                        summary.put("otherDisplayName", advisorName);
                                        summary.put("lastMessagePreview", "");
                                        summary.put("lastTimestamp", FieldValue.serverTimestamp());
                                        db.collection("chat_summaries").document(chatId).set(summary);
                                    }

                                    // Open ChatActivity
                                    Intent intent = new Intent(v.getContext(), ChatActivity.class);
                                    intent.putExtra("chatId", chatId);
                                    intent.putExtra("otherDisplayName", advisorName);
                                    v.getContext().startActivity(intent);
                                });
                    });
        });

        // Call button
        holder.callButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + advisor.getPhone()));
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return advisorList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView fullName, specialization, phone, experience;
        Button messageButton, callButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            fullName = itemView.findViewById(R.id.textFullName);
            specialization = itemView.findViewById(R.id.textSpecialization);
            phone = itemView.findViewById(R.id.textPhone);
            experience = itemView.findViewById(R.id.textExperience);
            messageButton = itemView.findViewById(R.id.buttonMessage);
            callButton = itemView.findViewById(R.id.buttonCall);
        }
    }
}
