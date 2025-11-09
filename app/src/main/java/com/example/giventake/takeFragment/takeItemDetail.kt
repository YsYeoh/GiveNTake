package com.example.giventake.takeFragment

import com.google.firebase.firestore.FirebaseFirestore
import android.widget.TextView
import android.os.Bundle
import android.content.Intent
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.example.giventake.R
import com.example.giventake.data.Item
import com.example.giventake.databinding.ActivityTakeItemDetailBinding
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.ktx.*
import com.google.firebase.ktx.Firebase
import com.squareup.picasso.Picasso

class takeItemDetail : AppCompatActivity() {
    private var firebaseFirestore: FirebaseFirestore? = null
    private var reference: DocumentReference? = null
    private var takRef: DocumentReference? = null
    private val item: Item? = null
    private lateinit var binding: ActivityTakeItemDetailBinding

    var itemImageURL2: ImageView? = null
    var itemNameTxt2: TextView? = null
    var itemDescriptionTxt2: TextView? = null
    var itemOwner2: TextView? = null
    var itemOwnerContactTxt2: TextView? = null

    var userID: String? = null

    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView<ActivityTakeItemDetailBinding>(this, R.layout.activity_take_item_detail)

        itemImageURL2 = binding.imageURL2
        itemNameTxt2 = binding.itemNameTxt2
        itemDescriptionTxt2 = binding.itemDescriptionTxt2
        itemOwner2 = binding.itemOwner2
        itemOwnerContactTxt2 = binding.itemOwnerContactTxt2

        val intent: Intent = getIntent()
        val product_id = intent.getStringExtra("product_id")
        val userId = intent.getStringExtra("userID")

        userID = userId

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
                    Picasso.get().load(image).into(itemImageURL2)
                    itemNameTxt2!!.text = name
                    itemDescriptionTxt2!!.text = description
                    itemOwner2!!.text = owner
                    itemOwnerContactTxt2!!.text = "+60 " + contact
                }
            }
        }

        binding.button4.setOnClickListener {

            updateToPending(product_id)
            finish()

        }

    }


    fun updateToPending(product_id: String){

        val db = Firebase.firestore
        val status = "Pending"
        val update = hashMapOf("status" to status, "taker" to userID)

        db.collection("Products")
            .document(product_id)
            .update(update as Map<String, Any>).addOnSuccessListener { documentReference ->
                Toast.makeText(applicationContext, "Pending Request Sent!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(applicationContext, "Some error occur, Please try again!", Toast.LENGTH_LONG).show()
            }

    }

}