package com.chinashb.www.mobileerp.adapter;

import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.chinashb.www.mobileerp.R;
import com.chinashb.www.mobileerp.bean.PlanGroupBean;
import com.chinashb.www.mobileerp.funs.OnItemClickListener;

import java.util.List;

/**
 * codex by john 2026-11-28 - 新版计划产线组
 */
public class PlanGroupAdapter extends RecyclerView.Adapter<PlanGroupAdapter.Holder> {

    private final List<PlanGroupBean> data;
    private final String typeText;
    private OnItemClickListener listener;

    public PlanGroupAdapter(List<PlanGroupBean> data, String typeText) {
        this.data = data;
        this.typeText = typeText;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.listview_wclist, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(Holder holder, int position) {
        final PlanGroupBean bean = data.get(position);
        holder.name.setText(bean.getListName());
        holder.type.setText(typeText);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.OnItemClick(v, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView name;
        TextView type;

        Holder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_listiew_wclist_name);
            type = itemView.findViewById(R.id.tv_listview_wclist_type);
        }
    }
}
