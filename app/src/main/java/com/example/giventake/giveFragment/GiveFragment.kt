package com.example.giventake.giveFragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.giventake.AddProductActivity
import com.example.giventake.FirestoreAdaptor
import com.example.giventake.R
import com.example.giventake.data.Item
import com.example.giventake.databinding.FragmentGiveBinding
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore


class GiveFragment : Fragment(), FirestoreAdaptor.onTakeItemClick {

    private var firebaseFirestore: FirebaseFirestore? = null
    private var adapter: FirestoreRecyclerAdapter<*, *>? = null
    private lateinit var binding: FragmentGiveBinding
    private val status = "Available"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View?{
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_give, container, false)
        firebaseFirestore = FirebaseFirestore.getInstance()

        val bundle = arguments
        val ownerID = bundle!!.getString("ownerID")
        //ownerID = requireArguments().getString("accountId").toString()
        //query
        //////////////////////
        val productRef = firebaseFirestore!!.collection("Products")
        val query = productRef.whereEqualTo("owner", ownerID).whereEqualTo("status",status)
        /////////////////////////

        //Recycle options
        val options = FirestoreRecyclerOptions.Builder<Item>()
            .setQuery(query, Item::class.java)
            .build()
        adapter = FirestoreAdaptor(options, this)
        //view holder
        binding.takeItemList.setHasFixedSize(true)
        binding.takeItemList.setLayoutManager(
            WrapContentLinearLayoutManager(
                context,
                LinearLayoutManager.VERTICAL,
                false
            ))
        binding.takeItemList.setAdapter(adapter)

        //Add product button
        binding.addProduct.setOnClickListener {
            val intent = Intent (getActivity(), AddProductActivity::class.java)
            intent.putExtra("owner", ownerID)
            startActivity(intent)
        }

        return binding.root
    }

    override fun onStop() {
        super.onStop()
        adapter!!.stopListening()
    }

    override fun onStart() {
        super.onStart()
        adapter!!.startListening()
    }

    override fun onItemClick(snapshot: DocumentSnapshot?, position: Int) {
        val intent = Intent(getActivity(), giveItemDetail::class.java)
        val id = snapshot!!.id
        intent.putExtra("product_id", id)
        startActivity(intent)
    }

    class WrapContentLinearLayoutManager : LinearLayoutManager {
        constructor(context: Context?) : super(context) {}
        constructor(context: Context?, orientation: Int, reverseLayout: Boolean) : super(
            context,
            orientation,
            reverseLayout
        ) {
        }

        constructor(
            context: Context?,
            attrs: AttributeSet?,
            defStyleAttr: Int,
            defStyleRes: Int
        ) : super(context, attrs, defStyleAttr, defStyleRes) {
        }

        override fun onLayoutChildren(recycler: RecyclerView.Recycler, state: RecyclerView.State) {
            try {
                super.onLayoutChildren(recycler, state)
            } catch (e: IndexOutOfBoundsException) {
                Log.e("TAG", "meet a IOOBE in RecyclerView")
            }
        }
    }
}
