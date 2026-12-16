package com.chinashb.www.mobileerp.adapter;

import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.chinashb.www.mobileerp.R;
import com.chinashb.www.mobileerp.bean.PlanManageRowBean;
import com.chinashb.www.mobileerp.funs.OnItemClickListener;

import java.util.List;

/**
 * codex by john 2026-11-28 - 新版生产计划列表
 */
public class PlanManageRowAdapter extends RecyclerView.Adapter<PlanManageRowAdapter.Holder> {

    private final List<PlanManageRowBean> data;
    private OnItemClickListener listener;

    public PlanManageRowAdapter(List<PlanManageRowBean> data) {
        this.data = data;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void addAll(List<PlanManageRowBean> rows) {
        if (rows != null) {
            data.addAll(rows);
        }
        notifyDataSetChanged();
    }

    public void setData(List<PlanManageRowBean> rows) {
        data.clear();
        if (rows != null) {
            data.addAll(rows);
        }
        notifyDataSetChanged();
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_plan_show_list_layout, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(Holder holder, int position) {
        final PlanManageRowBean bean = data.get(position);
        holder.workLine.setText(bean.getWcName());
        holder.type.setText(bean.getShiftNo() == 1 ? "白班" : "晚班");
        String model = firstNonEmpty(bean.getModelCode(), bean.getModelName(), "-");
        holder.model.setText(model);
        holder.detail.setText("日期 " + safe(bean.getMpiDate())
                + "  版本 " + safe(bean.getModelVersion())
                + "  数量 " + formatQty(bean.getQty()));
        StringBuilder remark = new StringBuilder();
        if (!TextUtils.isEmpty(bean.getRemark())) {
            remark.append("备注 ").append(bean.getRemark());
        }
        if (bean.isRework()) {
            if (remark.length() > 0) {
                remark.append("  ");
            }
            remark.append("返工");
        }
        if (!TextUtils.isEmpty(bean.getKisBillNo())) {
            if (remark.length() > 0) {
                remark.append("  ");
            }
            remark.append("金蝶 ").append(bean.getKisBillNo());
        }
        holder.remark.setText(remark.toString());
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

    private String safe(String value) {
        return TextUtils.isEmpty(value) ? "-" : value;
    }

    private String firstNonEmpty(String... values) {
        for (String value : values) {
            if (!TextUtils.isEmpty(value)) {
                return value;
            }
        }
        return "";
    }

    private String formatQty(double value) {
        return value == (long) value ? String.valueOf((long) value) : String.valueOf(value);
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView workLine;
        TextView type;
        TextView model;
        TextView detail;
        TextView remark;

        Holder(View itemView) {
            super(itemView);
            workLine = itemView.findViewById(R.id.plan_list_work_line_textView);
            type = itemView.findViewById(R.id.plan_list_type_textView);
            model = itemView.findViewById(R.id.plan_list_wc_name);
            detail = itemView.findViewById(R.id.plan_list_plan_detail_textView);
            remark = itemView.findViewById(R.id.plan_list_remark_textView);
        }
    }
}
