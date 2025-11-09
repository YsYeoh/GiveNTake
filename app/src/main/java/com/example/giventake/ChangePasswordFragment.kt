package com.example.giventake

import android.os.Bundle
import android.util.Log
import android.view.*
import androidx.fragment.app.Fragment
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.navigation.fragment.findNavController
import com.example.giventake.databinding.FragmentChangePasswordBinding
import com.example.giventake.databinding.FragmentHomeBinding
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class ChangePasswordFragment : Fragment() {

    private lateinit var binding: FragmentChangePasswordBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = DataBindingUtil.inflate<FragmentChangePasswordBinding>(inflater,
            R.layout.fragment_change_password,container,false)

        setHasOptionsMenu(true)

        val email = requireArguments().getString("email").toString()
        binding.textViewEmail.text = "Email: " + email

        binding.btnChange.setOnClickListener { view: View ->
            changePassword(binding, view)
        }

        return binding.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.findItem(R.id.nav_profile).setVisible(false)
        menu.findItem(R.id.nav_takerHome).setVisible(false)
        menu.findItem(R.id.nav_giverHome).setVisible(false)
        menu.findItem(R.id.nav_changePassword).setVisible(false)
        menu.findItem(R.id.nav_logout).setVisible(false)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.nav_back -> {
                this.findNavController().popBackStack()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun changePassword(binding: FragmentChangePasswordBinding, view: View) {
        val db = Firebase.firestore
        var accountId = ""
        val password = binding.editPasswordOld.text.toString()
        val password1 = binding.editPasswordNew1.text.toString()
        val password2 = binding.editPasswordNew2.text.toString()


        db.collection("Account").whereEqualTo("email", requireArguments().getString("email").toString()).whereEqualTo("password", password).limit(1)
            .get()
            .addOnSuccessListener { result ->
                if(result.isEmpty){
                    Toast.makeText(context, "Password Incorrect", Toast.LENGTH_LONG).show()
                }
                else{
                    for (document in result) {
                        accountId = document.id.toString()

                        if(password1.equals(password2)) {
                            val update = hashMapOf(
                                "password" to password1
                            )

                            db.collection("Account")
                                .document(accountId)
                                .update(update as Map<String, Any>)
                                .addOnSuccessListener { documentReference ->
                                    Toast.makeText(
                                        context,
                                        "Update Successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(
                                        context,
                                        "Some error occur, Please try again!",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }
                        else{
                            Toast.makeText(context, "New password and confirm password not match!", Toast.LENGTH_LONG).show()
                        }
                    }
                }

            }
            .addOnFailureListener { exception ->
                Log.e("Firestore", "Error Loading File: ${exception.toString()}");
            }
    }

}