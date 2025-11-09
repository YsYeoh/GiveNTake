package com.example.giventake.takeFragment

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.example.giventake.R
import com.example.giventake.data.Item
import com.example.giventake.databinding.ActivityTakeApprovedItemDetailBinding
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.squareup.picasso.Picasso

class takeApprovedItemDetail : AppCompatActivity() {

    private var firebaseFirestore: FirebaseFirestore? = null
    private var reference: DocumentReference? = null
    private var takRef: DocumentReference? = null
    private val item: Item? = null
    private lateinit var binding:ActivityTakeApprovedItemDetailBinding

    var itemImageURL4: ImageView? = null
    var itemNameTxt4: TextView? = null
    var itemDescriptionTxt4: TextView? = null
    var itemOwner4: TextView? = null
    var itemOwnerContactTxt4: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView<ActivityTakeApprovedItemDetailBinding>(this, R.layout.activity_take_approved_item_detail)

        itemImageURL4 = binding.imageURL4
        itemNameTxt4 = binding.itemNameTxt4
        itemDescriptionTxt4 = binding.itemDescriptionTxt4
        itemOwner4 = binding.itemOwner4
        itemOwnerContactTxt4 = binding.itemOwnerContactTxt4

        val intent: Intent = getIntent()
        val product_id = intent.getStringExtra("product_id")

        firebaseFirestore = FirebaseFirestore.getInstance()
        reference = firebaseFirestore!!.collection("Products").document(product_id!!)
        reference!!.get().addOnCompleteListener { task ->
            val ownID = task.result.getString("owner")
            takRef = firebaseFirestore!!.collection("Account").document(ownID!!)
            takRef!!.get().addOnCompleteListener { takTask ->
                if (task.result.exists()) {
                    val image = task.result.getString("image")
                    val name = task.result.getString("name")
                    val description = task.result.getString("description")
                    val owner = takTask.result.getString("name")
                    val contact = takTask.result.getString("contact")
                    Picasso.get().load(image).into(itemImageURL4)
                    itemNameTxt4!!.text = name
                    itemDescriptionTxt4!!.text = description
                    itemOwner4!!.text = owner
                    itemOwnerContactTxt4!!.text = "+60 " + contact
                }
            }
        }

        binding.button6.setOnClickListener {


        }

    }
}