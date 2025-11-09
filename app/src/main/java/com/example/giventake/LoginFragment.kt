package com.example.giventake

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.example.giventake.databinding.FragmentLoginBinding
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class LoginFragment : Fragment() {

    private lateinit var binding: FragmentLoginBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = DataBindingUtil.inflate<FragmentLoginBinding>(inflater,
            R.layout.fragment_login,container,false)

        setHasOptionsMenu(true)

        binding.btnLogin.setOnClickListener { view : View ->

            onLogin(binding, view)
        }

        binding.btnRegister.setOnClickListener { view : View ->
            view.findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        binding.btnForgetPassword.setOnClickListener { view: View ->
            view.findNavController().navigate(R.id.action_loginFragment_to_forgetPasswordFragment)
        }

        return binding.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.findItem(R.id.nav_back).setVisible(false)
        menu.findItem(R.id.nav_profile).setVisible(false)
        menu.findItem(R.id.nav_takerHome).setVisible(false)
        menu.findItem(R.id.nav_giverHome).setVisible(false)
        menu.findItem(R.id.nav_changePassword).setVisible(false)
        menu.findItem(R.id.nav_logout).setVisible(false)
    }

    private fun onLogin(binding: FragmentLoginBinding, view: View){
        val db = Firebase.firestore


        db.collection("Account").whereEqualTo("email", binding.editTextTextEmailAddress.text.toString()).whereEqualTo("password", binding.editTextTextPassword.text.toString()).limit(1)
            .get()
            .addOnSuccessListener { result ->
                if(result.isEmpty){
                    Toast.makeText(context, "Email or password incorrect, Please try agian!", Toast.LENGTH_LONG).show()
                }
                else{
                    for (document in result) {
                        val bundle = Bundle()
                        bundle.putString("email", document.get("email").toString())
                        bundle.putString("id", document.id.toString())
                        view.findNavController().navigate(R.id.action_loginFragment_to_homeFragment, bundle)
                    }
                }
            }
            .addOnFailureListener { exception ->
                Log.e("Firestore", "Error Loading File: ${exception.toString()}");
            }
    }


}