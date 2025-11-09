package com.example.giventake.giveFragment

import com.google.firebase.firestore.FirebaseFirestore
import android.widget.TextView
import android.os.Bundle
import android.content.Intent
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.example.giventake.R
import com.example.giventake.data.Item
import com.example.giventake.databinding.ActivityGiveItemDetailBinding
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.squareup.picasso.Picasso

class giveItemDetail : AppCompatActivity() {
    private var firebaseFirestore: FirebaseFirestore? = null
    private var reference: DocumentReference? = null
    private val item: Item? = null
    private lateinit var binding: ActivityGiveItemDetailBinding

    var itemImageURL1: ImageView? = null
    var itemNameTxt1: EditText? = null
    var itemDescriptionTxt1: EditText? = null
    var productId: String? = null

    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView<ActivityGiveItemDetailBinding>(this, R.layout.activity_give_item_detail)

        itemImageURL1 = binding.imageURL1
        itemNameTxt1 = binding.itemNameTxt1
        itemDescriptionTxt1 = binding.itemDescriptionTxt1
        val intent: Intent = getIntent()
        val id = intent.getStringExtra("product_id")
        productId = id
        firebaseFirestore = FirebaseFirestore.getInstance()
        reference = firebaseFirestore!!.collection("Products").document(id!!)
        reference!!.get().addOnCompleteListener { task ->
            if (task.result.exists()) {
                val image = task.result.getString("image")
                val name = task.result.getString("name")
                val description = task.result.getString("description")
                Picasso.get().load(image).into(itemImageURL1)
                binding.itemNameTxt1!!.setText(task.result.getString("name").toString())
                binding.itemDescriptionTxt1!!.setText(task.result.getString("description").toString())

            }
        }

        binding.editBtn.setOnClickListener {

            editDetail(id)
            finish()

        }

        binding.btnDelete.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setMessage("Are you sure you want to Delete?")
                .setCancelable(false)
                .setPositiveButton("Yes") { dialog, id ->
                    // Delete selected item from database
                    firebaseFirestore!!.collection("Products").document(productId!!).delete()
                    Toast.makeText(this, "Delete successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("No") { dialog, id ->
                    // Dismiss the dialog
                    dialog.dismiss()
                }
            val alert = builder.create()
            alert.show()
        }

    }

    private fun editDetail(product_id: String){

        val db = Firebase.firestore
        val name = binding.itemNameTxt1.text.toString()
        val description = binding.itemDescriptionTxt1.text.toString()
        val update = hashMapOf("name" to name, "description" to description)

        db.collection("Products")
            .document(product_id)
            .update(update as Map<String, Any>).addOnSuccessListener { documentReference ->
                Toast.makeText(applicationContext, "Details Edit Successfully!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(applicationContext, "Some error occur, Please try again!", Toast.LENGTH_LONG).show()
            }

    }

}