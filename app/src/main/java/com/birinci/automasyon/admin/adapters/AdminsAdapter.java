package com.birinci.automasyon.admin.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.birinci.automasyon.R;
import com.birinci.automasyon.User;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class AdminsAdapter extends RecyclerView.Adapter<AdminsAdapter.ViewHolder> {

    public UserInterface userInterface;
    private Context mContext;
    private List<User> userList;

    public AdminsAdapter(Context mContext, List<User> users) {
        this.userList = users;
        this.mContext = mContext;
        //this.productInterface = (ProductInterface) mContext;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View rootView = LayoutInflater.from(mContext).inflate(R.layout.user_item, parent, false);
        return new ViewHolder(rootView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final User user = userList.get(position);


        holder.name.setText(user.getName());
        holder.status.setText(user.getSetatus());

        holder.image2.setText(String.valueOf(position + 1));
            
           /* holder.view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    productInterface.onButtonClick(product.getId(),1);    
                }
            });*/
   /*     holder.edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                productInterface.onButtonClick(product.getId(),2);
            }
        });*/
        holder.delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                userInterface.onButtonClick(user, 3);
            }
        });

    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public interface UserInterface {
        public void onButtonClick(User user, int op);

    }

    protected class ViewHolder extends RecyclerView.ViewHolder {


        protected TextView name, status, image2;

        protected ImageButton delete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);


            this.name = itemView.findViewById(R.id.name);
            this.status = itemView.findViewById(R.id.status);
            this.image2 = itemView.findViewById(R.id.imageViewProfileImage2);
            this.delete = itemView.findViewById(R.id.delete);
            /*    this.edit= itemView.findViewById(R.id.edit);*/


        }
    }

}
