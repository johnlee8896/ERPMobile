package com.chinashb.www.mobileerp;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.annotation.RequiresApi;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.chinashb.www.mobileerp.basicobject.Item_Lot_Inv;
import com.chinashb.www.mobileerp.basicobject.PartsEntity;
import com.chinashb.www.mobileerp.bean.BigAreaSumBean;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.IntentConstant;
import com.chinashb.www.mobileerp.warehouse.StockQueryPartItemActivity;
import com.chinashb.www.mobileerp.widget.CommProgressDialog;
import com.chinashb.www.mobileerp.widget.CustomRecyclerView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/***
 * @date 创建时间 2019/8/9 10:57
 * @author 作者: xxblwf
 * @description 零部件查询后中间过渡页面
 */

public class PartItemMiddleActivity extends BaseActivity {
    @BindView(R.id.part_middle_item_list) CustomRecyclerView itemRecyclerView;
    //这个是从生产投料直接查库存过来的
    private PartsEntity selected_itemFromIssue;
    //这个是零件大区分类过来的，两者都要保留
    private BigAreaSumBean selected_item;
    private int requestCode = IntentConstant.Intent_Request_Code_Inv_Query_Middle_from_Activity_To_Activity;
    private boolean isFromIssue = false;
    // 查询库存期间显示，避免中间页面长时间空白。
    private CommProgressDialog progressDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_part_item_middle_layout);
        ButterKnife.bind(this);

        requestCode = getIntent().getIntExtra("InvQueryMiddleRequestCode", IntentConstant.Intent_Request_Code_Inv_Query_Middle_from_Activity_To_Activity);
        if (requestCode == IntentConstant.Intent_Request_Code_Inv_Query_Middle_from_Activity_To_Activity_From_Issue) {
            selected_itemFromIssue = (PartsEntity) getIntent().getSerializableExtra("selected_item");
            isFromIssue = true;
        }else if(requestCode == IntentConstant.Intent_Request_Code_Inv_Query_Middle_from_Dialog_To_Activity_But_Same_Issue){
            selected_itemFromIssue = (PartsEntity) getIntent().getSerializableExtra("selected_item");
            isFromIssue = true;
        } else {
            selected_item = (BigAreaSumBean) getIntent().getParcelableExtra("selected_item");
        }
        QueryPartInvItemAsyncTask task = new QueryPartInvItemAsyncTask();
        if (isFromIssue) {
            task.execute(selected_itemFromIssue.getItem_ID());
        } else {

            task.execute(selected_item.getItemID(), selected_item.getISL_ID());
        }
    }

    private class QueryPartInvItemAsyncTask extends AsyncTask<Integer, Void, List<Item_Lot_Inv>> {
        @Override
        protected List<Item_Lot_Inv> doInBackground(Integer... params) {
            int itemId = params[0];
            if (isFromIssue) {
                String js = WebServiceUtil.getQueryPartInvItem(UserSingleton.get().getUserInfo().getBu_ID(), itemId);
                Gson gson = new Gson();
                List<Item_Lot_Inv> itemLotInvList = gson.fromJson(js, new TypeToken<List<Item_Lot_Inv>>() {
                }.getType());
                return itemLotInvList;
            } else {

                int islId = params[1];
                //            String js = WebServiceUtil.getQueryPartInvItem(UserSingleton.get().getUserInfo().getBu_ID(), itemId);
                //            2024-02-28 john由之前的改为加大区域过滤
                String js = WebServiceUtil.getQueryPartBigAreaSubInv(UserSingleton.get().getUserInfo().getBu_ID(), itemId, islId);
                Gson gson = new Gson();
                List<Item_Lot_Inv> itemLotInvList = gson.fromJson(js, new TypeToken<List<Item_Lot_Inv>>() {
                }.getType());
                return itemLotInvList;
            }
        }

        @Override
        protected void onPreExecute() {
            if (progressDialog == null) {
                progressDialog = new CommProgressDialog.Builder(PartItemMiddleActivity.this)
                        .setTitle("正在获取数据")
                        .setCancelable(false)
                        .setTouchOutsideCancel(false)
                        .create();
            }
            progressDialog.show();
        }

        @RequiresApi(api = Build.VERSION_CODES.M)
        @Override
        protected void onPostExecute(List<Item_Lot_Inv> itemLotInvList) {

            dismissProgressDialog();

            if (itemLotInvList != null && itemLotInvList.size() > 0) {
//                int count = 0;
                //// TODO: 2021/1/29 // TODO: 2021/1/29 // TODO: 2021/1/29 // TODO: 2021/1/29 这段代码不知道当初作什么用的，之后要详细查一下
//                HashMap<String,ArrayList<Item_Lot_Inv>> map = new HashMap<>();
//                List<String> stockNumberList = new ArrayList<>();
//                for (Item_Lot_Inv entity : itemLotInvList){
//                    if (!TextUtils.isEmpty(entity.getIstName())){
//                        String[] strArray = entity.getIstName().split("#");
//                        if (strArray.length > 0 && !strArray[0].contains("#")){
//                        //todo  之前的# 好像不对  对于特殊字符的转义如点，要加转义符，android可以用[]
////                        String[] strArray = entity.getIstName().split("[.]");
////                        if (strArray.length > 0 && !strArray[0].contains("[.]")){
//                            if (!stockNumberList.contains(strArray[0])){
//                                stockNumberList.add(strArray[0]);
//                                ArrayList<Item_Lot_Inv> list = new ArrayList<>();
//                                list.add(entity);
//                                map.put(strArray[0],list);
//
//                            }else{
//                                ArrayList<Item_Lot_Inv> arrayList = map.get(strArray[0]);
//                                if (arrayList != null){
//                                    arrayList.add(entity);
//                                }
//                                map.put(strArray[0],arrayList);
//                            }
//                        }
//                    }
//                }


//                HashMap<String, ArrayList<Item_Lot_Inv>> map = (HashMap<String, ArrayList<Item_Lot_Inv>>) getIntent().getSerializableExtra(IntentConstant.Intent_Part_middle_map);
//                if (map != null) {
//                    itemLayout.removeAllViews();
//                    for (String mapKey : map.keySet()) {
////                        TextView textView = new TextView(PartItemMiddleActivity.this);
//                        View view = LayoutInflater.from(PartItemMiddleActivity.this).inflate(R.layout.item_part_middle_show_layout, null);
//                        TextView textView = view.findViewById(R.id.item_part_middle_textView);
//                        double count = 0;
//                        for (Item_Lot_Inv entity : map.get(mapKey)) {
//                            count += entity.getInvQty();
//                        }
//                        textView.setText(String.format("%s库，库存为%s,批次：%s", mapKey, CommonUtil.DecimalFormat(count)
////                                ,map.get(mapKey).get(0).getLotNo()));
//                                ,map.get(mapKey).get(0).getManuLotNo()));
////                        textView.setGravity(Gravity.CENTER);
////                        textView.setTextSize(30);
//                        textView.setOnClickListener(v -> {
//                            Intent intent = new Intent(PartItemMiddleActivity.this, StockQueryPartItemActivity.class);
////                intent.putExtra("selected_item", (Serializable) );
//                            intent.putExtra(IntentConstant.Intent_Part_middle_map_list, map.get(mapKey));
//                            intent.putExtra("selected_item", (Serializable) selected_item);
//                            startActivityForResult(intent, 100);
//                        });
//                        itemLayout.addView(view);
//                    }
//                }


                renderItemList(itemLotInvList);
                /*
                itemLayout.removeAllViews();
                for (Item_Lot_Inv entity : itemLotInvList) {
//                        TextView textView = new TextView(PartItemMiddleActivity.this);
                    View view = LayoutInflater.from(PartItemMiddleActivity.this).inflate(R.layout.item_part_middle_show_layout, null);
                    TextView textView = view.findViewById(R.id.item_part_middle_textView);
                    double count = 0;
//                    for (Item_Lot_Inv entity : map.get(mapKey)) {
//                        count += entity.getInvQty();
//                    }
                    if (entity.getFreezedInv() > 0) {

                        textView.setText(String.format("%s库，库存为%s,批次：%s 冻结库存:%s", entity.getIstName(), entity.getInvQty()
//                                ,map.get(mapKey).get(0).getLotNo()));
                                , entity.getLotNo(), entity.getFreezedInv() + ""));
                        textView.setTextColor(getColor(R.color.color_red_E94156));
                    } else {
                        textView.setText(String.format("%s库，库存为%s,批次：%s ", entity.getIstName(), entity.getInvQty()
                                , entity.getLotNo()));
                    }
//                        textView.setGravity(Gravity.CENTER);
//                        textView.setTextSize(30);
                    textView.setOnClickListener(v -> {
//                        if (isFromIssue){

                        Intent intent = new Intent(PartItemMiddleActivity.this, StockQueryPartItemActivity.class);
                        //                intent.putExtra("selected_item", (Serializable) );
                        ArrayList<Item_Lot_Inv> tempItemLotInvList = new ArrayList<>();
                        tempItemLotInvList.add(entity);
                        //                        intent.putExtra(IntentConstant.Intent_Part_middle_map_list, map.get(mapKey));
                        intent.putExtra(IntentConstant.Intent_Part_middle_map_list, tempItemLotInvList);
                        //这个可以 不用了
//                        intent.putExtra("selected_item", (Serializable) selected_item);
                        //                        startActivityForResult(intent, 100);
                        startActivityForResult(intent, requestCode);
//                        }else{
//                            Intent intent = new Intent(PartItemMiddleActivity.this, StockQueryPartItemActivity.class);
//                            //                intent.putExtra("selected_item", (Serializable) );
//                            ArrayList<Item_Lot_Inv> tempItemLotInvList = new ArrayList<>();
//                            tempItemLotInvList.add(entity);
//                            //                        intent.putExtra(IntentConstant.Intent_Part_middle_map_list, map.get(mapKey));
//                            intent.putExtra(IntentConstant.Intent_Part_middle_map_list, tempItemLotInvList);
//                            intent.putExtra("selected_item", (Serializable) selected_item);
//                            //                        startActivityForResult(intent, 100);
//                            startActivityForResult(intent, requestCode);
//                        }
                    });
                    itemLayout.addView(view);
                }
                */

                //// TODO: 2019/8/9 这里直接执行startActivity会报错,最终查出原因是  Parcel: unable to marshal value com.chinashb.www.mobileerp.basicobject.Item_Lot_Inv@db03312
                //没有序列化

            }
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

        @Override
        protected void onCancelled() {
            dismissProgressDialog();
        }
    }

    // RecyclerView 只创建可见条目并复用，不再一次拆建全部视图。
    private void renderItemList(List<Item_Lot_Inv> itemLotInvList) {
        PartItemMiddleAdapter adapter = new PartItemMiddleAdapter(
                this,
                itemLotInvList,
                this::openItemDetail);
        itemRecyclerView.setAdapter(adapter);
    }

    private void openItemDetail(Item_Lot_Inv entity) {
        ArrayList<Item_Lot_Inv> tempItemLotInvList = new ArrayList<>();
        tempItemLotInvList.add(entity);
        Intent intent = new Intent(PartItemMiddleActivity.this, StockQueryPartItemActivity.class);
        intent.putExtra(IntentConstant.Intent_Part_middle_map_list, tempItemLotInvList);
        startActivityForResult(intent, requestCode);
    }

    // 单行结果适配器，让布局解析和文本格式化只发生在可见条目上。
    private static class PartItemMiddleAdapter extends RecyclerView.Adapter<PartItemMiddleAdapter.ItemViewHolder> {
        private final List<Item_Lot_Inv> data;
        private final LayoutInflater inflater;
        private final int normalTextColor;
        private final int frozenTextColor;
        private final OnItemClickListener listener;

        interface OnItemClickListener {
            void onItemClick(Item_Lot_Inv item);
        }

        PartItemMiddleAdapter(Context context, List<Item_Lot_Inv> data, OnItemClickListener listener) {
            this.data = data == null ? new ArrayList<Item_Lot_Inv>() : data;
            this.inflater = LayoutInflater.from(context);
            this.normalTextColor = ContextCompat.getColor(context, R.color.black);
            this.frozenTextColor = ContextCompat.getColor(context, R.color.color_red_E94156);
            this.listener = listener;
        }

        @Override
        public ItemViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = inflater.inflate(R.layout.item_part_middle_show_layout, parent, false);
            return new ItemViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ItemViewHolder holder, int position) {
            final Item_Lot_Inv entity = data.get(position);
            if (entity.getFreezedInv() > 0) {
                holder.textView.setText(String.format(
                        "%s库，库存为%s,批次：%s 冻结库存:%s",
                        entity.getIstName(),
                        entity.getInvQty(),
                        entity.getLotNo(),
                        String.valueOf(entity.getFreezedInv())));
                holder.textView.setTextColor(frozenTextColor);
            } else {
                holder.textView.setText(String.format(
                        "%s库，库存为%s,批次：%s ",
                        entity.getIstName(),
                        entity.getInvQty(),
                        entity.getLotNo()));
                holder.textView.setTextColor(normalTextColor);
            }
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(entity);
                }
            });
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class ItemViewHolder extends RecyclerView.ViewHolder {
            final TextView textView;

            ItemViewHolder(View itemView) {
                super(itemView);
                textView = itemView.findViewById(R.id.item_part_middle_textView);
            }
        }
    }

    @Override
    protected void onDestroy() {
        dismissProgressDialog();
        super.onDestroy();
    }

    private void dismissProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }
}
