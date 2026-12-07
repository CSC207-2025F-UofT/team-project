package Entities;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class UserProfileTest {
    @Test
    public void factoryInitializesAllProfileFields() {
        UserProfile profile = UserProfile.UserProfileFactory(
                "alice", "Alice", "Example", 28, "Other", "Engineer",
                "Biography", "https://example.com", "profile.png", "spotify-alice");

        assertEquals("alice", profile.getUsername());
        assertEquals("Alice", profile.getFirstName());
        assertEquals("Example", profile.getLastName());
        assertEquals(28, profile.getAge());
        assertEquals("Other", profile.getGender());
        assertEquals("Engineer", profile.getOccupation());
        assertEquals("Biography", profile.getBiography());
        assertEquals("https://example.com", profile.getContactUrl());
        assertEquals("profile.png", profile.getProfilePictureUrl());
        assertEquals("spotify-alice", profile.getSpotifyUserId());
    }

    @Test
    public void settersUpdateEveryMutableProfileField() {
        UserProfile profile = UserProfile.UserProfileFactory(
                "alice", null, null, 0, null, null, null, null, null, null);

        profile.setFirstName("Alice");
        profile.setLastName("Example");
        profile.setAge(28);
        profile.setGender("Other");
        profile.setOccupation("Engineer");
        profile.setBiography("Biography");
        profile.setContactUrl("https://example.com");
        profile.setProfilePictureUrl("profile.png");
        profile.setSpotifyUserId("spotify-alice");

        assertEquals("Alice", profile.getFirstName());
        assertEquals("Example", profile.getLastName());
        assertEquals(28, profile.getAge());
        assertEquals("Other", profile.getGender());
        assertEquals("Engineer", profile.getOccupation());
        assertEquals("Biography", profile.getBiography());
        assertEquals("https://example.com", profile.getContactUrl());
        assertEquals("profile.png", profile.getProfilePictureUrl());
        assertEquals("spotify-alice", profile.getSpotifyUserId());
    }
}
