package com.example.giventake

import android.os.Bundle
import android.util.Log
import android.view.*
import androidx.fragment.app.Fragment
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import com.example.giventake.databinding.FragmentRegisterBinding
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class RegisterFragment : Fragment() {
    private lateinit var binding: FragmentRegisterBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = DataBindingUtil.inflate<FragmentRegisterBinding>(inflater,
            R.layout.fragment_register,container,false)

        setHasOptionsMenu(true)

        binding.btnSubmit.setOnClickListener { view : View ->
            register(binding, view)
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

    private fun register(binding: FragmentRegisterBinding, view: View){
        val password1 = binding.editTextTextPassword2.text.toString()
        val password2 = binding.editTextTextPassword3.text.toString()
        val email = binding.editTextTextEmailAddress2.text.toString()
        val contact = binding.editTextPhone.text.toString()
        val name = binding.editTextTextPersonName.text.toString()
        if(password1.equals(password2)){
            val db = Firebase.firestore

            db.collection("Account").whereEqualTo("email", email).limit(1)
                .get()
                .addOnSuccessListener { result ->
                    if(result.isEmpty){
                        // Create a new user with a first, middle, and last name
                        val user = hashMapOf(
                            "email" to email,
                            "password" to password1,
                            "name" to name,
                            "contact" to contact
                        )

                        db.collection("Account")
                            .add(user)
                            .addOnSuccessListener { documentReference ->
                                val bundle = Bundle()
                                bundle.putString("email", email)
                                bundle.putString("id", documentReference.id)
                                view.findNavController().navigate(R.id.action_registerFragment_to_homeFragment, bundle)
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(context, "Some error occur, Please try again!", Toast.LENGTH_LONG).show()
                            }
                    }
                    else{
                        Toast.makeText(context, "Email was registered before, please try to login!", Toast.LENGTH_LONG).show()
                    }

                }
                .addOnFailureListener { exception ->
                    Log.e("Firestore", "Error Loading File: ${exception.toString()}");
                }
        }
        else{
            Toast.makeText(context, "Password and confirm password are not match", Toast.LENGTH_LONG).show()
        }




    }

}