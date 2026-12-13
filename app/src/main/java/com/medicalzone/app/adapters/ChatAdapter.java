package com.medicalzone.app.adapters;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.R;
import com.medicalzone.app.models.ChatMessage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Chat bubbles for the assistant, the user, and an animated typing indicator. */
public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final List<ChatMessage> items = new ArrayList<>();
    private final SimpleDateFormat time = new SimpleDateFormat("hh:mm a", Locale.ENGLISH);

    public void add(ChatMessage m) {
        items.add(m);
        notifyItemInserted(items.size() - 1);
    }

    /** Removes the typing bubble if present. */
    public void removeTyping() {
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i).sender == ChatMessage.TYPING) {
                items.remove(i);
                notifyItemRemoved(i);
                return;
            }
        }
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).sender;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == ChatMessage.TYPING) {
            return new TypingHolder(inf.inflate(R.layout.item_chat_typing, parent, false));
        }
        int layout = viewType == ChatMessage.USER ? R.layout.item_chat_user : R.layout.item_chat_bot;
        return new BubbleHolder(inf.inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage m = items.get(position);
        if (holder instanceof BubbleHolder) {
            BubbleHolder h = (BubbleHolder) holder;
            h.text.setText(m.text);
            String stamp = time.format(new Date(m.time));
            h.time.setText(m.meta == null ? stamp : stamp + "  ·  " + m.meta);
            // The newest bubble rises in from where it was sent.
            if (position == items.size() - 1) {
                h.itemView.setAlpha(0f);
                h.itemView.setTranslationY(24f);
                h.itemView.animate().alpha(1f).translationY(0f).setDuration(260).start();
            } else {
                h.itemView.setAlpha(1f);
                h.itemView.setTranslationY(0f);
            }
        } else if (holder instanceof TypingHolder) {
            ((TypingHolder) holder).start();
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        if (holder instanceof TypingHolder) ((TypingHolder) holder).stop();
        super.onViewRecycled(holder);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class BubbleHolder extends RecyclerView.ViewHolder {
        final TextView text, time;

        BubbleHolder(View v) {
            super(v);
            text = v.findViewById(R.id.tvBubble);
            time = v.findViewById(R.id.tvBubbleTime);
        }
    }

    static class TypingHolder extends RecyclerView.ViewHolder {
        private final View[] dots;
        private final List<ObjectAnimator> animators = new ArrayList<>();

        TypingHolder(View v) {
            super(v);
            dots = new View[]{v.findViewById(R.id.dot1), v.findViewById(R.id.dot2), v.findViewById(R.id.dot3)};
        }

        void start() {
            stop();
            for (int i = 0; i < dots.length; i++) {
                ObjectAnimator a = ObjectAnimator.ofFloat(dots[i], View.TRANSLATION_Y, 0f, -8f, 0f);
                a.setDuration(600);
                a.setStartDelay(i * 120L);
                a.setRepeatCount(ValueAnimator.INFINITE);
                a.start();
                animators.add(a);
            }
        }

        void stop() {
            for (ObjectAnimator a : animators) a.cancel();
            animators.clear();
        }
    }
}
