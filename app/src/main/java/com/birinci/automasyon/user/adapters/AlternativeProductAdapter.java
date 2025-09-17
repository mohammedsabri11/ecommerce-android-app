package com.birinci.automasyon.user.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.birinci.automasyon.Product;
import com.birinci.automasyon.R;
import com.birinci.automasyon.Url;
import com.bumptech.glide.Glide;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class AlternativeProductAdapter extends RecyclerView.Adapter<AlternativeProductAdapter.ViewHolder> {

    public ProductInterface productInterface;
    private Context mContext;
    private List<Product> productList;

    public AlternativeProductAdapter(Context mContext, List<Product> productList) {
        this.productList = productList;
        this.mContext = mContext;
        //this.productInterface = (ProductInterface) mContext;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View rootView = LayoutInflater.from(mContext).inflate(R.layout.product_al_item, parent, false);
        return new ViewHolder(rootView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Product product = productList.get(position);


        holder.name.setText(product.getName());
        holder.description.setText(product.getAbout());
      
        
         /*   
            holder.view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    productInterface.onButtonClick(product.getId(),1);    
                }
            });
        holder.edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                productInterface.onButtonClick(product.getId(),2);
            }
        })*/
      /*  holder.delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                productInterface.onButtonClick(product.getId(),3);
            }
        });*/
        if (!product.getImageName() .equals("default") ) {
            Glide.with(mContext).load(Url.URL_LOAD_IMAGE + product.getImageName()) .fitCenter().into(holder.imageViewProductImage);

        }else
            holder.imageViewProductImage.setImageDrawable(mContext.getResources().getDrawable(R.drawable.image_placeholder,null));
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public interface ProductInterface {
        public void onButtonClick(String Comment_ID, int op);

        public void onButtonClick(Product product, int op);
    }

    protected class ViewHolder extends RecyclerView.ViewHolder {


        protected TextView name;
        protected TextView description;
        /*  protected ImageButton view;
          protected ImageButton edit;
          protected ImageButton delete;*/
        protected ImageView imageViewProductImage;

        ViewHolder(@NonNull View itemView) {
            super(itemView);


            this.name = itemView.findViewById(R.id.name);
            this.description = itemView.findViewById(R.id.description);
           /* this.view = itemView.findViewById(R.id.view);
            this. delete= itemView.findViewById(R.id.delete);
            this.edit= itemView.findViewById(R.id.edit);*/
            this.imageViewProductImage = itemView.findViewById(R.id.imageViewProductImage);

        }
    }

}
