package com.example.giventake

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.example.giventake.databinding.ActivityTakeBinding
import com.example.giventake.takeFragment.ApprovedFragment
import com.example.giventake.takeFragment.PendingFragment
import com.example.giventake.takeFragment.TakeFragment
import kotlinx.android.synthetic.main.activity_give.*
import kotlinx.android.synthetic.main.activity_take.*
import kotlinx.android.synthetic.main.activity_take.bottom_navigation

class TakeActivity : AppCompatActivity() {

    private val takeFragment = TakeFragment()
    private val pendingFragment = PendingFragment()
    private val approvedFragment = ApprovedFragment()
    private lateinit var binding: ActivityTakeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView<ActivityTakeBinding>(this, R.layout.activity_take)

        val ownerId = intent.getStringExtra("accountId").toString()

        replaceFragment(takeFragment, ownerId)

        //Change page based on bottom navigation bar selection
        bottom_navigation.setOnItemSelectedListener {
            when(it.itemId){
                R.id.ic_give -> replaceFragment(takeFragment, ownerId)
                R.id.ic_pending -> replaceFragment(pendingFragment, ownerId)
                R.id.ic_approved -> replaceFragment(approvedFragment, ownerId)
            }
            true
        }
    }

    //Replace fragment page
    private fun replaceFragment(fragment: Fragment, ownerId: String){
        if(fragment!=null){
            val mBundle = Bundle()
            mBundle.putString("ownerID", ownerId)
            val transaction = supportFragmentManager.beginTransaction()
            fragment.arguments = mBundle
            transaction.replace(R.id.fragment_container, fragment)
            transaction.commit()
        }
    }
}