package com.example.giventake.takeFragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.AttributeSet
import android.util.Log
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.giventake.FirestoreAdaptor
import com.example.giventake.R
import com.example.giventake.data.Item
import com.example.giventake.databinding.FragmentTakeBinding
import com.example.giventake.giveFragment.GiveFragment
import com.example.giventake.giveFragment.giveItemDetail
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

class TakeFragment : Fragment(), FirestoreAdaptor.onTakeItemClick {

    private var firebaseFirestore: FirebaseFirestore? = null
    private var adapter: FirestoreRecyclerAdapter<*, *>? = null
    private lateinit var binding: FragmentTakeBinding
    private val status = "Available"
    private  var uid: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View?{
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_take, container, false)
        firebaseFirestore = FirebaseFirestore.getInstance()

        val bundle = arguments
        val userID = bundle!!.getString("ownerID")
        uid = userID
        //query
        //////////////////////
        val productRef = firebaseFirestore!!.collection("Products")
        val query = productRef.whereEqualTo("status", status)
        /////////////////////////

        //Recycle options
        val options = FirestoreRecyclerOptions.Builder<Item>()
            .setQuery(query, Item::class.java)
            .build()
        adapter = FirestoreAdaptor(options, this)
        //view holder
        binding.itemList.setHasFixedSize(true)
        binding.itemList.setLayoutManager(
            WrapContentLinearLayoutManager(
                context,
                LinearLayoutManager.VERTICAL,
                false
            )
        )
        binding.itemList.setAdapter(adapter)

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
        val intent = Intent(getActivity(), takeItemDetail::class.java)
        val product_id = snapshot!!.id
        intent.putExtra("product_id", product_id)
        intent.putExtra("userID", uid)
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