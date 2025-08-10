package com.handheld.uhfrdemo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.handheld.uhfr.R;

import java.util.List;

/**
 * Created by lbx on 2017/3/13.
 */
public class ProductAdapter extends BaseAdapter {

    private List<ProductDataModel> list ;
    private Context context ;

    public ProductAdapter(Context context , List<ProductDataModel> list){
        this.context = context ;
        this.list = list ;
    }
    @Override

    public int getCount() {
        return list.size() ;
    }

    @Override
    public Object getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        try {
            ViewHolder holder;
            if (convertView == null) {
                holder = new ViewHolder();
                convertView = LayoutInflater.from(context).inflate(R.layout.product_epc, null);
                holder.tVProduct = (TextView) convertView.findViewById(R.id.textView_product);
                holder.tvCode = (TextView) convertView.findViewById(R.id.textView_code);
                holder.tvId = (TextView) convertView.findViewById(R.id.textView_id);
                holder.tvCount = (TextView) convertView.findViewById(R.id.textView_count);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }
            if (list != null && !list.isEmpty()) {
                int id = position + 1;
                holder.tvId.setText("" + id);
                holder.tvCode.setText(list.get(position).getCode());
                holder.tVProduct.setText(list.get(position).getProduct());
                holder.tvCount.setText("" + list.get(position).getCount());
            }
        }catch (Exception e){

        }

        return convertView;
    }

    private class ViewHolder {
    	TextView tVProduct;
        TextView tvCode;
        TextView tvId ;
        TextView tvCount ;
    }
}
