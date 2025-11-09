package com.example.giventake;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.firebase.firestore.DocumentSnapshot;
import com.squareup.picasso.Picasso;
import com.example.giventake.data.Item;

public class FirestoreAdaptor extends FirestoreRecyclerAdapter<Item, FirestoreAdaptor.ItemViewHolder> {

    private onTakeItemClick onTakeItemClick;

    /**
     * Create a new RecyclerView adapter that listens to a Firestore Query.  See {@link
     * FirestoreRecyclerOptions} for configuration options.
     *
     * @param options
     */
    public FirestoreAdaptor(FirestoreRecyclerOptions<Item> options, onTakeItemClick click) {
        super(options);
        this.onTakeItemClick = click;
    }

    @Override
    protected void onBindViewHolder(@NonNull ItemViewHolder holder, int position, @NonNull Item model) {
        holder.list_name.setText(model.getName());
        holder.list_description.setText(model.getDescription());
        Picasso.get().load(model.getImage()).into(holder.list_image);
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.single_take_item_list, parent, false);
        return new ItemViewHolder(view);
    }

    public class ItemViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{

        private TextView list_name;
        private TextView list_description;
        private ImageView list_image;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);

            list_name = itemView.findViewById(R.id.itemNameTxt);
            list_description = itemView.findViewById(R.id.itemDescriptionTxt);
            list_image = itemView.findViewById(R.id.imageURL);

            itemView.setOnClickListener(this);

        }


        @Override
        public void onClick(View view) {
            onTakeItemClick.onItemClick(getSnapshots().getSnapshot(getAbsoluteAdapterPosition()), getAbsoluteAdapterPosition());
        }
    }

    public interface onTakeItemClick{
        void onItemClick(DocumentSnapshot snapshot, int position);
    }

}
