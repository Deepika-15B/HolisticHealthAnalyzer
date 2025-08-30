package com.hello.echocare;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TestAdapter extends RecyclerView.Adapter<TestAdapter.ViewHolder> {

    private List<TestModel> testList;
    private Context context;

    public TestAdapter(List<TestModel> testList, Context context) {
        this.testList = testList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_test, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TestModel test = testList.get(position);
        holder.testName.setText(test.getTestName());
        holder.testIcon.setImageResource(test.getTestIcon());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, test.getTestActivity());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return testList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView testName;
        ImageView testIcon;

        public ViewHolder(View itemView) {
            super(itemView);
            testName = itemView.findViewById(R.id.testName);
            testIcon = itemView.findViewById(R.id.testIcon);
        }
    }
}
