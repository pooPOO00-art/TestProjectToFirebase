package com.example.testprojecttofirebase;

import android.content.Intent;
import android.os.Bundle;
//import android.view.View; 람다 표현이 아닌 익명 클래스 표현일 경우
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
       Button goRegister=findViewById(R.id.buttonRegister); // goRegister은 내가 선언한 변수임

       goRegister.setOnClickListener(v -> //람다를 사용한 표현
               startActivity(new Intent(MainActivity.this, RegisterActivity.class)));


//       goRegister.setOnClickListener(new View.OnClickListener(){ 람다 표현이 아닌 익명 클래스 표현이 경우
//           @Override
//           public void onClick(View v){
//               startActivity(new Intent(MainActivity.this, RegisterActivity.class));
//            }
//       });
    }
}