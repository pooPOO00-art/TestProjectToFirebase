package com.example.testprojecttofirebase; // ← 네 패키지명에 맞춰 수정

// ====== import (SDK/안드로이드 표준 클래스들) ======
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;          // 문자열 공백 체크용
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;          // Firebase 인증 SDK
import com.google.firebase.auth.AuthResult;
import com.google.firebase.firestore.FirebaseFirestore; // Firestore SDK
import com.google.firebase.firestore.FieldValue;       // 서버 타임스탬프

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    // ====== 필드(멤버 변수): 이 클래스가 계속 들고 있을 객체들 ======
    private FirebaseAuth auth;               // Firebase Auth 인스턴스 (로그인/회원가입 담당)  [변수]
    private FirebaseFirestore db;            // Firestore 인스턴스 (데이터베이스)             [변수]

    private EditText etName;                 // 사용자 이름 입력 필드                        [변수]
    private EditText etEmail;                // 이메일 입력 필드                             [변수]
    private EditText etPassword;             // 비밀번호 입력 필드                           [변수]
    //private Button btnRegister;  main 에서 했던 것 처럼 지역 변수로, 단 멤버 변수로 사용할 수 도 있음.

    // ====== 생명주기 메서드: 화면이 처음 생성될 때 호출됨 ======
    @Override                                  // 부모(AppCompatActivity)의 onCreate를 재정의한다는 의미
    protected void onCreate(Bundle savedInstanceState) { // [메서드]
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);      // 이 액티비티가 사용할 XML 레이아웃 지정

        // 1) Firebase 인스턴스 준비
        auth = FirebaseAuth.getInstance();               // [메서드] 싱글톤 획득?
        db   = FirebaseFirestore.getInstance();          // [메서드] 싱글톤 획득

        // 2) XML에 있는 View들을 찾아와서 필드에 연결(findViewById)
        //    (네가 준 XML의 id를 그대로 사용)
        etName     = findViewById(R.id.registerName);                // Name
        etEmail    = findViewById(R.id.registerEmail);   // Email
        etPassword = findViewById(R.id.registerPassword);       // Password
        Button btnRegister= findViewById(R.id.button3);                     // 회원가입 버튼 지역변수

        // 3) 버튼 클릭 리스너 등록: 눌리면 registerUser() 실행
        btnRegister.setOnClickListener(v -> registerUser());
    }

    // ====== 실제 회원가입 로직 ======
    private void registerUser() { // [메서드]
        // 1) 입력값 가져오기
        final String username = etName.getText().toString().trim();
        final String email    = etEmail.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();

        // 2) 아주 기본적인 유효성 검사
        if (TextUtils.isEmpty(username)) {
            etName.setError("이름을 입력하세요");
            etName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("이메일을 입력하세요"); //에러 아이콘 +메시지 뷰레벨의 유효성 오류 예외처리(콜백,liavdata아님)
            etEmail.requestFocus(); //키보드 포커스를 입력창으로 이동
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPassword.setError("비밀번호는 6자 이상");
            etPassword.requestFocus();
            return;
        }

        // 3) Firebase Auth로 회원 만들기 (이메일/비밀번호)
        auth.createUserWithEmailAndPassword(email, password) // [메서드]
                .addOnCompleteListener(this, task -> {            // 완료 콜백
                    if (task.isSuccessful()) {
                        // 회원가입 성공 → UID 얻기
                        AuthResult result = task.getResult();
                        if (result != null && result.getUser() != null) {
                            String uid = result.getUser().getUid();

                            // Firestore에 사용자 문서를 저장 (문서ID를 UID로)
                            saveUserDoc(uid, username, email);

                            Toast.makeText(this, "회원가입 성공", Toast.LENGTH_SHORT).show();
                            // 메인으로 이동 (원하면 로그인 화면 등 다른 화면으로 바꿔도 됨)
                            navigateToMain();
                        }
                    } else {
                        // 실패 → 에러 메시지 표시
                        String msg = (task.getException() != null) ? task.getException().getMessage() : "알 수 없는 오류";
                        Toast.makeText(this, "회원가입 실패: " + msg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    // ====== Firestore에 사용자 문서 저장 ======
    private void saveUserDoc(String uid, String username, String email) { // [메서드]
        // Firestore에 저장할 데이터 맵 구성
        Map<String, Object> user = new HashMap<>();
        user.put("uid", uid);
        user.put("username", username);
        user.put("email", email);
        user.put("createdAt", FieldValue.serverTimestamp()); // 서버 시간 저장(옵션)

        // 컬렉션 "users" 아래, 문서ID를 uid로 고정해서 저장 (권장)
        db.collection("users").document(uid)           // [메서드 체인]
                .set(user)                                   // 덮어쓰기/생성
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, "프로필 저장 완료", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "프로필 저장 실패: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // ====== 화면 전환 (메인으로) ======
    private void navigateToMain() { // [메서드]
        startActivity(new Intent(RegisterActivity.this,MainActivity.class));
        //Intent i = new Intent(this, MainActivity.class); // Intent: “이 액티비티(MainActivity)를 실행해”
        //startActivity(i);                                // 화면 전환
        //finish();                                        // 현재(RegisterActivity) 종료 (뒤로가기 방지)
    }
}
