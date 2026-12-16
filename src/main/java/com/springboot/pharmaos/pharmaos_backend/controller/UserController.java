package com.springboot.pharmaos.pharmaos_backend.controller;

import com.springboot.pharmaos.pharmaos_backend.dto.LoginDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.PasswordResetRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.UserDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.DocumentVerificationStatus;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;
import com.springboot.pharmaos.pharmaos_backend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pharmaos1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

//    @PostMapping("/login")
//    public ResponseEntity<UserDTO> login(@RequestBody LoginDTO loginDTO) {
//        if (userService.authenticateUser(loginDTO)) {
//            return userService.getUserProfile(Integer.parseInt(loginDTO.userId()))
//                    .map(ResponseEntity::ok)
//                    .orElseGet(() -> ResponseEntity.notFound().build());
//        }
//        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
//    }

//    @GetMapping("/profile/{userId}")//later on, we just receive the temporary auth token only, not the credentials
//    public ResponseEntity<UserDTO> getUserProfile(@RequestBody LoginDTO loginDTO) {//currently we are not hashing the password, it is a later implementation
//        if(userService.authenticateUser(loginDTO)){//the token will be authenticated
//            return userService.getUserProfile(Integer.parseInt(loginDTO.userId()))//currently the userID is formatted as integer, later on ot will be changed to a templated string
//                    .map(ResponseEntity::ok)
//                    .orElseGet(() -> ResponseEntity.notFound().build());
//        }else{
//            return ResponseEntity.status(404).body(null);//since the status is not OK, the app won't try to fetch info from the null value
//        }
//    }
//
//    @PostMapping("/register")
//    public ResponseEntity<UserDetails> registerUser(@RequestBody UserDetails userDetails) {
//        UserDetails registeredUser = userService.registerUser(userDetails);
//        return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
//    }
//
//    @PatchMapping("/profile/{userId}")
//    public ResponseEntity<UserDetails> updateUserProfile(@PathVariable("userId") String userId, @RequestBody UserDetails updatedInfo) {
//        return ResponseEntity.ok(userService.updateUserProfile(Integer.parseInt(userId), updatedInfo));//after transforming userId to formatted string, we will skip converting it to integer
//    }
//
//    @PostMapping("/password-reset")
//    public ResponseEntity<String> passwordReset(@RequestBody PasswordResetRequestDTO resetRequest) {
//        boolean success = userService.resetPassword(resetRequest);
//        if (success) {
//            return ResponseEntity.ok("Password reset successfully.");
//        }
//        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid credentials or email.");
//    }


    //based on the role of the user, only few documents will be available for review, remaining will be NULL
    //because it is better to have three different methods, than a single method with three if statements.
//    @PostMapping("/msubmitdocuments")
//    public ResponseEntity<DocumentVerificationStatus> mSubmitLegalDocuments(@RequestBody LegalDocumentVerification documents){//manufacturer
//        return userService.verifyLegalDocumentsM(documents);
//    }
//
//    @PostMapping("/bsubmitdocuments")
//    public ResponseEntity<DocumentVerificationStatus> bSubmitLegalDocuments(@RequestBody LegalDocumentVerification documents){
//        return userService.verifyLegalDocumentsB(documents);
//    }
//
//    @PostMapping("/ssubmitdocuments")
//    public ResponseEntity<DocumentVerificationStatus> sSubmitLegalDocuments(@RequestBody LegalDocumentVerification documents){
//        return userService.verifyLegalDocumentsS(documents);
//    }
//
//    @GetMapping("/trackDocumentVerification/{role}")
//    public ResponseEntity<DocumentVerificationStatus> getDocumentVerificationStatus(@PathVariable UserRole role){//token check will be done automatically in the background
//        //userId will be fetched from the JWT
//        String userId = "userID";
//        return userService.trackDocumentVerificationProgress(userId);
//    }

}