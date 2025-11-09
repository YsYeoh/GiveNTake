package com.example.giventake

import android.os.Bundle
import android.util.Log
import android.view.*
import androidx.fragment.app.Fragment
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import com.example.giventake.databinding.FragmentForgetPasswordBinding
import com.example.giventake.databinding.FragmentLoginBinding
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase


class ForgetPasswordFragment : Fragment() {

    private lateinit var binding: FragmentForgetPasswordBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = DataBindingUtil.inflate<FragmentForgetPasswordBinding>(inflater,
            R.layout.fragment_forget_password,container,false)

        setHasOptionsMenu(true)

        binding.btnSubmit.setOnClickListener { view: View ->
            onSubmit(binding, view)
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

    private fun onSubmit(binding: FragmentForgetPasswordBinding, view: View){
        val db = Firebase.firestore


        db.collection("Account").whereEqualTo("email", binding.editTextTextEmailAddress.text.toString()).limit(1)
            .get()
            .addOnSuccessListener { result ->
                if(result.isEmpty){
                    Toast.makeText(context, "Email are not registered, Please try again", Toast.LENGTH_LONG).show()
                }
                else{
                    for (document in result) {
                        val bundle = Bundle()
                        bundle.putString("id", document.id.toString())
                        bundle.putString("email", document.get("email").toString())
                        view.findNavController().navigate(R.id.action_forgetPasswordFragment_to_resetPasswordFragment, bundle)
                    }
                }

            }
            .addOnFailureListener { exception ->
                Log.e("Firestore", "Error Loading File: ${exception.toString()}");
            }
    }

}