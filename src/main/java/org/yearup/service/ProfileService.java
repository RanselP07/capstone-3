package org.yearup.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

import java.util.Optional;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    public Profile getByUserId(int userId) {
        return this.profileRepository.findById(userId).orElse(null);
    }

    public Profile updateProfile(Profile newProfile, int userId) {
        Profile oldProfile = this.profileRepository.findById(userId).orElse(null);

        if(oldProfile == null){
            System.out.print("Exception:");
            throw new EntityNotFoundException();
        }

        oldProfile.setFirstName(newProfile.getFirstName());
        oldProfile.setLastName(newProfile.getLastName());
        oldProfile.setPhone(newProfile.getPhone());
        oldProfile.setEmail(newProfile.getEmail());
        oldProfile.setAddress(newProfile.getAddress());
        oldProfile.setCity(newProfile.getCity());
        oldProfile.setState(newProfile.getState());
        oldProfile.setZip(newProfile.getZip());

        return this.profileRepository.save(oldProfile);
    }
}
