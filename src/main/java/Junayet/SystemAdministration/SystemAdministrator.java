package Junayet.SystemAdministration;

import com.example.finalproject.User;

import java.security.Permission;
import java.util.List;

public class SystemAdministrator extends User {

    private int adminID;
    private List<Permission> assignedPermission;

    public SystemAdministrator(int userID, String name, String email, String password, String accountStatus, String userRole, int adminID, List<Permission> assignedPermission) {
        super(userID, name, email, password, accountStatus, userRole);
        this.adminID = adminID;
        this.assignedPermission = assignedPermission;
    }

    public int getAdminID() {
        return adminID;
    }

    public void setAdminID(int adminID) {
        this.adminID = adminID;
    }

    public List<Permission> getAssignedPermission() {
        return assignedPermission;
    }

    public void setAssignedPermission(List<Permission> assignedPermission) {
        this.assignedPermission = assignedPermission;
    }

    @Override
    public String toString() {
        return "SystemAdministrator{" +
                "adminID=" + adminID +
                ", assignedPermission=" + assignedPermission +
                '}';
    }
}
