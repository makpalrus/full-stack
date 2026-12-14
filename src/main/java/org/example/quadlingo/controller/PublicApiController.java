package org.example.quadlingo.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.quadlingo.User;
import org.example.quadlingo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.Map;

@RestController
public class PublicApiController {
    private final UserService users;
    public PublicApiController(UserService users){this.users=users;}

    @GetMapping("/api/home")
    public Object home(HttpServletRequest request){
        User user=users.getCurrentUser();
        return Map.of("loggedIn",user!=null,"name",user==null?"":user.getName(),
                "nextPage",user==null?"/login":users.isAdmin()?"/admin/profile":"/learn/dashboard","csrfToken",csrf(request));
    }

    @GetMapping("/api/auth/csrf")
    public Object csrfToken(HttpServletRequest request){
        User user=users.getCurrentUser();
        return Map.of("csrfToken",csrf(request),"loggedIn",user!=null);
    }

    @PostMapping("/api/auth/register")
    @SecurityRequirement(name = "csrfToken")
    public Object register(@RequestBody RegisterRequest body){
        try{
            if(body==null)throw new IllegalArgumentException("Complete all registration fields.");
            users.addUser(body.name(),body.email(),body.password());
            return Map.of("registered",true,"message","Account created. You can now log in.");
        }catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,e.getMessage());}
    }

    private String csrf(HttpServletRequest request){CsrfToken token=(CsrfToken)request.getAttribute(CsrfToken.class.getName());return token==null?"":token.getToken();}
    public record RegisterRequest(String name,String email,String password){}
}
