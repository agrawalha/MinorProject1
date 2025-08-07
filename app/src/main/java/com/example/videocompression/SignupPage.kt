package com.example.videocompression

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.videocompression.databinding.ActivitySignupPageBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.database

class SignupPage : AppCompatActivity() {
    private lateinit var binding:ActivitySignupPageBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var email:String
    private lateinit var username:String
    private lateinit var password: String
    private lateinit var repeatpass:String

    private lateinit var database:DatabaseReference
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySignupPageBinding.inflate(layoutInflater)
        auth = FirebaseAuth.getInstance()
        database = Firebase.database.reference


   binding.registerbutton.setOnClickListener {
        email = binding.enteremail.text.toString().trim()
        username = binding.enterusername.text.toString().trim()
        password = binding.enterpasswoord.text.toString().trim()
        repeatpass = binding.enterrepeatpassword.text.toString().trim()
       if(email.isBlank()||username.isBlank()||password.isBlank()||repeatpass.isBlank()) {
           Toast.makeText(this, "Enter All The Details", Toast.LENGTH_SHORT).show()
       }
       else if(repeatpass!=password) {
           Toast.makeText(this, "Pasword Does Not MAtch With The Repeat Password", Toast.LENGTH_SHORT).show()
       }
       else {
           createaccount(email,password)
       }
   }

        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    private fun createaccount(email:String,password:String) {
        auth.createUserWithEmailAndPassword(email,password).addOnCompleteListener { task->
            if(task.isSuccessful) {
                Toast.makeText(this, "Account Created Successfully", Toast.LENGTH_SHORT).show()
                saveuserinfo()
                val intent = Intent(this,MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                val exception = task.exception
                if (exception is FirebaseAuthUserCollisionException) {
                    Toast.makeText(this, "Email already in use. Please log in instead.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Account Creation Failed: ${exception?.message}", Toast.LENGTH_LONG).show()
                }
                Log.e("Account", "createaccount:Failure", exception)
            }
        }
    }

    private fun saveuserinfo(){
        email = binding.enteremail.text.toString().trim()
        username = binding.enterusername.text.toString().trim()
        password = binding.enterpasswoord.text.toString().trim()
        repeatpass = binding.enterrepeatpassword.text.toString().trim()
        val user = UserModal(email,username,password)
        val userid:String = FirebaseAuth.getInstance().currentUser!!.uid
        database.child("UsersData").child(userid).setValue(user)
    }

}