//Sprint 3 and 4 unit tests by Grace Chawla
package com.example.sprint1;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.sprint1.model.Frequency;
import com.example.sprint1.model.Group;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;


public class GraceUnitTest {

    
    @Test
    public void testAddFriend() {
        List<String> friendsList = new ArrayList<>();
        String friendId = "friend123";
        
        assertFalse(friendsList.contains(friendId));
        assertEquals(0, friendsList.size());
        
        friendsList.add(friendId);
        
        assertTrue(friendsList.contains(friendId));
        assertEquals(1, friendsList.size());
    }
    
       
    @Test
    public void testNoUser() {
        String currentUserId = "currentUser";
        String query = "user";
        
        List<String> allUserIds = new ArrayList<>();
        allUserIds.add("currentUser");
        allUserIds.add("user123");
        allUserIds.add("anotherUser");
        
        List<String> filteredUsers = new ArrayList<>();
        
        String lowerQuery = query.toLowerCase();
        
        for (String id : allUserIds) {
            if (id.toLowerCase().contains(lowerQuery) && !id.equals(currentUserId)) {
                filteredUsers.add(id);
            }
        }
        
        assertEquals(2, filteredUsers.size());
        assertFalse(filteredUsers.contains(currentUserId));
        assertTrue(filteredUsers.contains("user123"));
        assertTrue(filteredUsers.contains("anotherUser"));
    }
   
    @Test
    public void testGroupCreation() {
        Group group = new Group(
                "test123",
                "Study",
                "g@gt.edu",
                "Save for Books",
                250.0,
                Frequency.WEEKLY,
                "textbook savings"
        );

        assertEquals("test123", group.getId());
        assertEquals("Study", group.getName());
        assertEquals("g@gt.edu", group.getCreatorEmail());
        assertEquals("Save for Books", group.getChallengeTitle());
        assertEquals(250.0, group.getGoalAmount(), 0.001);
        assertEquals(Frequency.WEEKLY, group.getFrequency());
        assertEquals("textbook savings", group.getNotes());
    }

    @Test
    public void testGroupGoalAmount() {
        Group group = new Group(
                "test456",
                "Fitness",
                "g@gt.edu",
                "Gym Membership Goal",
                500.0,
                Frequency.MONTHLY,
                "Monthly fitness savings"
        );

        assertEquals(500.0, group.getGoalAmount(), 0.001);

        group.setGoalAmount(750.0);
        assertEquals(750.0, group.getGoalAmount(), 0.001);

        group.setGoalAmount(1000.0);
        assertEquals(1000.0, group.getGoalAmount(), 0.001);
    }

    @Test
    public void testGroupSetters() {
        Group group = new Group();

        group.setId("abc123");
        group.setName("Book Club");
        group.setCreatorEmail("cr@cr.edu");
        group.setChallengeTitle("Reading Challenge");
        group.setGoalAmount(300.0);
        group.setFrequency(Frequency.DAILY);
        group.setNotes("Daily reading fund");

        assertEquals("abc123", group.getId());
        assertEquals("Book Club", group.getName());
        assertEquals("cr@cr.edu", group.getCreatorEmail());
        assertEquals("Reading Challenge", group.getChallengeTitle());
        assertEquals(300.0, group.getGoalAmount(), 0.001);
        assertEquals(Frequency.DAILY, group.getFrequency());
        assertEquals("Daily reading fund", group.getNotes());
    }

    @Test
    public void testGroupFrequency() {
        Group group = new Group(
                "id1",
                "Travel Fund",
                "re@rt.edu",
                "Summer Trip",
                1000.0,
                Frequency.WEEKLY,
                "Save for vacation"
        );

        assertEquals(Frequency.WEEKLY, group.getFrequency());

        group.setFrequency(Frequency.MONTHLY);
        assertEquals(Frequency.MONTHLY, group.getFrequency());

        group.setFrequency(Frequency.DAILY);
        assertEquals(Frequency.DAILY, group.getFrequency());
    }
}
