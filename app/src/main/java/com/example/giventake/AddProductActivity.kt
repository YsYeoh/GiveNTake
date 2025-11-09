package com.example.giventake

import android.Manifest
import android.app.Activity
import android.app.ProgressDialog
import android.content.ClipData
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.example.giventake.AddProductActivity
import com.example.giventake.databinding.ActivityAddProductBinding
import com.example.giventake.databinding.ActivityGiveBinding
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.UploadTask
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.lang.Exception
import com.example.giventake.data.Item

class AddProductActivity() : AppCompatActivity() {

    private lateinit var binding: ActivityAddProductBinding
    private val PICK_IMAGE_REQUEST = 1
    private val CAPTURE_IMAGE_REQUEST = 2
    val PRODUCT_TABLE = "Products"
    var btn_submit: Button? = null
    var input_productImage: ImageView? = null
    var new_product: Item = Item()
    var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    var ownerID:String = ""



    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView<ActivityAddProductBinding>(this, R.layout.activity_add_product)
        ownerID = intent.getStringExtra("owner").toString()
        bind_views()
    }

    var input_productName: EditText? = null
    var input_productDescription: EditText? = null
    private fun bind_views() {
        new_product.product_id = db.collection(PRODUCT_TABLE).document().getId()
        btn_submit = binding.buttonSubmit
        input_productName = binding.inputProductName
        input_productDescription = binding.inputProductDescription
        input_productImage = binding.inputProductImage
        progressDialog = ProgressDialog(this)
        if (ContextCompat.checkSelfPermission(
                this@AddProductActivity,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this@AddProductActivity,
                arrayOf(Manifest.permission.CAMERA),
                100
            )
        }
        input_productImage!!.setOnClickListener { imageSelectPopUp() }
        btn_submit!!.setOnClickListener {
            if (bb != null) {
                submit_product(bb!!)
            } else {
                submit_product()
            }
        }
    }

    private fun imageSelectPopUp() {
        val imageSelectPUM = PopupMenu(this, input_productImage)
        imageSelectPUM.menuInflater.inflate(R.menu.imageselectpopup_menu, imageSelectPUM.menu)
        imageSelectPUM.setOnMenuItemClickListener(PopupMenu.OnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.image_capture -> {
                    takeImage()
                    true
                }
                R.id.image_choose -> {
                    chooseImage()
                    true
                }
                else -> true
            }
        })
        imageSelectPUM.show()
    }

    private fun chooseImage() {
        val intent = Intent()
        intent.setType("image/*")
        intent.setAction(Intent.ACTION_GET_CONTENT)
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST)
    }

    private fun takeImage() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, CAPTURE_IMAGE_REQUEST)
    }

    private var imagePath: Uri? = null
    private var bb: ByteArray? = null
    protected override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if ((requestCode == PICK_IMAGE_REQUEST) && (resultCode == Activity.RESULT_OK) && (data != null)) {
            imagePath = data.getData()
            try {
                val bitmap: Bitmap =
                    MediaStore.Images.Media.getBitmap(getContentResolver(), imagePath)
                input_productImage!!.setImageBitmap(bitmap)
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        if (requestCode == CAPTURE_IMAGE_REQUEST) {
            val thumbnail: Bitmap = data!!.getExtras()!!.get("data") as Bitmap
            input_productImage!!.setImageBitmap(thumbnail)
            val bytes = ByteArrayOutputStream()
            thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes)
            bb = bytes.toByteArray()
        }
    }

    var progressDialog: ProgressDialog? = null
    var storage_ref_main: StorageReference? = null
    private fun submit_product() {
        new_product.name = input_productName!!.getText().toString()
        if (new_product.name!!.isEmpty()) {
            Toast.makeText(this, "Product name can't be empty", Toast.LENGTH_SHORT).show()
            return
        }
        new_product.description = input_productDescription!!.getText().toString()
        if (new_product.description!!.isEmpty()) {
            Toast.makeText(this, "Product description can't be empty", Toast.LENGTH_SHORT).show()
            return
        }
        new_product.owner = ownerID
        new_product.status = "Available"
        new_product.taker = ""
        if (imagePath == null) {
            Toast.makeText(this, "You must select product photo", Toast.LENGTH_SHORT).show()
            return
        }
        progressDialog?.setTitle("Uploading...")
        progressDialog?.show()
        storage_ref_main = FirebaseStorage.getInstance().getReference()
        storage_ref_main!!.child("products/" + new_product.product_id).putFile(imagePath!!).addOnSuccessListener({
            Toast.makeText(this@AddProductActivity, "Done!", Toast.LENGTH_SHORT).show()
            storage_ref_main!!.child("products/" + new_product.product_id).getDownloadUrl().addOnSuccessListener({
                new_product.image = it.toString()
                upload_to_firestore()
            }).addOnFailureListener({
            }).addOnCompleteListener({
            })
        }).addOnFailureListener({
            Toast.makeText(this@AddProductActivity, "Failed!", Toast.LENGTH_SHORT).show()
        }).addOnCompleteListener({
            progressDialog?.hide()
        })
    }

    private fun submit_product(bb: ByteArray) {
        new_product.name = input_productName!!.getText().toString()
        if (new_product.name!!.isEmpty()) {
            Toast.makeText(this, "Product name can't be empty", Toast.LENGTH_SHORT).show()
            return
        }
        new_product.description = input_productDescription!!.getText().toString()
        if (new_product.description!!.isEmpty()) {
            Toast.makeText(this, "Product description can't be empty", Toast.LENGTH_SHORT).show()
            return
        }
        new_product.owner = ownerID
        new_product.status = "Available"
        new_product.taker = ""
        progressDialog?.setTitle("Uploading...")
        progressDialog?.show()
        storage_ref_main = FirebaseStorage.getInstance().getReference()
        storage_ref_main!!.child("products/" + new_product.product_id).putBytes(bb).addOnSuccessListener({
            Toast.makeText(this@AddProductActivity, "Success", Toast.LENGTH_SHORT).show()
            storage_ref_main!!.child("products/" + new_product.product_id).getDownloadUrl().addOnSuccessListener({
                new_product.image = it.toString()
                upload_to_firestore()
            })
        }).addOnFailureListener({
            Toast.makeText(this@AddProductActivity, "Failed!", Toast.LENGTH_SHORT).show()
        }).addOnCompleteListener({
            progressDialog?.hide()
        })
    }

    private fun upload_to_firestore() {
        Toast.makeText(this, "Time to upload", Toast.LENGTH_SHORT).show()
        db.collection(PRODUCT_TABLE).document(new_product.product_id!!).set(new_product).addOnSuccessListener({
            progressDialog?.hide()
            Toast.makeText(this@AddProductActivity, "Upload successful", Toast.LENGTH_SHORT).show()
            finish()
        }).addOnFailureListener({
            progressDialog?.hide()
            Toast.makeText(this@AddProductActivity, "Upload failed because " + it.message, Toast.LENGTH_LONG).show()
        })
    }
}