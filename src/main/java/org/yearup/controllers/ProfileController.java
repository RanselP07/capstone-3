package org.yearup.controllers;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.Optional;


@RestController
// add the annotation to make this controller the endpoint for the following url - http://localhost:8080/profile
@RequestMapping("/profile")
// only logged-in users should have access to these actions
@PreAuthorize("hasRole('USER')")
public class ProfileController {

    private final ProfileService  profileService;
    private final UserService userService;

    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    //TODO: ask Dave why it's giving me optional
    @GetMapping
    public ResponseEntity<Profile> getProfile(Principal principal)
    {
        int userId = userService.getIdByUsername(principal.getName());

        // get the user's info from their profile
        Profile profile;
        try {
            profile = this.profileService.getByUserId(userId);
        } catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(profile);
    }

    @PutMapping
    public ResponseEntity<Profile> updateProfile(Principal principal, @RequestBody Profile newProfile){
        int userId = userService.getIdByUsername(principal.getName());

        // gets the user profile and adjust the profile info
        Profile savedProfile;
        try {
            savedProfile = this.profileService.updateProfile(newProfile, userId);
        } catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(savedProfile);
    }
}
