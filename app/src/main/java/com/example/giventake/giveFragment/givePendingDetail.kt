package com.example.giventake.giveFragment

import com.google.firebase.firestore.FirebaseFirestore
import android.widget.TextView
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentTransaction
import com.example.giventake.AddProductActivity
import com.example.giventake.R
import com.example.giventake.data.Item
import com.example.giventake.databinding.ActivityGivePendingDetailBinding
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_give_pending_detail.*

class givePendingDetail : AppCompatActivity() {
    private var firebaseFirestore: FirebaseFirestore? = null
    private var reference: DocumentReference? = null
    private var takRef: DocumentReference? = null
    private val item: Item? = null
    private lateinit var binding: ActivityGivePendingDetailBinding

    var itemImageURL1: ImageView? = null
    var itemNameTxt1: TextView? = null
    var itemDescriptionTxt1: TextView? = null
    var itemTaker: TextView? = null
    var itemTakerContactTxt: TextView? = null
    var phoneNum: String? = null

    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView<ActivityGivePendingDetailBinding>(this, R.layout.activity_give_pending_detail)

        itemImageURL1 = binding.imageURL1
        itemNameTxt1 = binding.itemNameTxt1
        itemDescriptionTxt1 = binding.itemDescriptionTxt1
        itemTaker = binding.itemTaker
        itemTakerContactTxt = binding.itemTakerContactTxt

        val intent: Intent = getIntent()
        val id = intent.getStringExtra("product_id")
        firebaseFirestore = FirebaseFirestore.getInstance()
        reference = firebaseFirestore!!.collection("Products").document(id!!)

        reference!!.get().addOnCompleteListener { task ->

            if (task.result.exists()) {

                val takID = task.result.getString("taker")

                takRef = firebaseFirestore!!.collection("Account").document(takID!!)

                takRef!!.get().addOnCompleteListener{ takTask ->

                    if(takTask.result.exists()){
                        val image = task.result.getString("image")
                        val name = task.result.getString("name")
                        val description = task.result.getString("description")
                        val taker = takTask.result.getString("name")
                        val contact = takTask.result.getString("contact")
                        phoneNum = takTask.result.getString("contact")
                        Picasso.get().load(image).into(itemImageURL1)
                        itemNameTxt1!!.text = name
                        itemDescriptionTxt1!!.text = description
                        itemTaker!!.text = taker
                        itemTakerContactTxt!!.text = "+60 " + contact
                    }
                }
            }
        }

        binding.buttonApprove.setOnClickListener {
            updateToApproved(id)
            finish()
        }

        binding.buttonReject.setOnClickListener {
            updateToRejected(id)
            finish()
        }

        binding.buttonContact.setOnClickListener{
            val url = "https://api.whatsapp.com/send?phone=+60$phoneNum"
            val i = Intent(Intent.ACTION_VIEW)
            i.data = Uri.parse(url)
            startActivity(i)
        }
    }

    fun updateToApproved(id: String){

        val db = Firebase.firestore
        val status = "Approved"
        val update = hashMapOf("status" to status)

        db.collection("Products")
            .document(id)
            .update(update as Map<String, Any>).addOnSuccessListener { documentReference ->
                Toast.makeText(applicationContext, "Giving Approved", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(applicationContext, "Some error occur, Please try again!", Toast.LENGTH_LONG).show()
            }

    }

    fun updateToRejected(id: String){
        val db = Firebase.firestore
        val status = "Available"
        val update = hashMapOf("status" to status, "taker" to " ")

        db.collection("Products")
            .document(id)
            .update(update as Map<String, Any>).addOnSuccessListener { documentReference ->
                Toast.makeText(applicationContext, "Giving Rejected", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(applicationContext, "Some error occur, Please try again!", Toast.LENGTH_LONG).show()
            }

    }


}