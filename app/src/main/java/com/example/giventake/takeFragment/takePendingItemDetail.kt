package com.example.giventake.takeFragment

import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.example.giventake.R
import com.example.giventake.data.Item
import com.example.giventake.databinding.ActivityTakeItemDetailBinding
import com.example.giventake.databinding.ActivityTakePendingItemDetailBinding
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.squareup.picasso.Picasso

class takePendingItemDetail : AppCompatActivity() {

    private var firebaseFirestore: FirebaseFirestore? = null
    private var reference: DocumentReference? = null
    private var takRef: DocumentReference? = null
    private val item: Item? = null
    private lateinit var binding: ActivityTakePendingItemDetailBinding

    var itemImageURL3: ImageView? = null
    var itemNameTxt3: TextView? = null
    var itemDescriptionTxt3: TextView? = null
    var itemOwner3: TextView? = null
    var itemOwnerContactTxt3: TextView? = null
    var phoneNum: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView<ActivityTakePendingItemDetailBinding>(this, R.layout.activity_take_pending_item_detail)

        itemImageURL3 = binding.imageURL3
        itemNameTxt3 = binding.itemNameTxt3
        itemDescriptionTxt3 = binding.itemDescriptionTxt3
        itemOwner3 = binding.itemOwner3
        itemOwnerContactTxt3 = binding.itemOwnerContactTxt3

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
                    phoneNum = takTask.result.getString("contact")
                    Picasso.get().load(image).into(itemImageURL3)
                    itemNameTxt3!!.text = name
                    itemDescriptionTxt3!!.text = description
                    itemOwner3!!.text = owner
                    itemOwnerContactTxt3!!.text = "+60 " + contact
                }
            }
        }

        binding.button5.setOnClickListener {

            val db = Firebase.firestore
            val status = "Available"
            val update = hashMapOf("status" to status, "taker" to " ")

            db.collection("Products")
                .document(product_id)
                .update(update as Map<String, Any>).addOnSuccessListener { documentReference ->
                    Toast.makeText(applicationContext, "Taking Request Cancelled!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(applicationContext, "Some error occur, Please try again!", Toast.LENGTH_LONG).show()
                }

            finish()

        }

        binding.buttonContact.setOnClickListener{
            val url = "https://api.whatsapp.com/send?phone=+60$phoneNum"
            val i = Intent(Intent.ACTION_VIEW)
            i.data = Uri.parse(url)
            startActivity(i)
        }

    }
}