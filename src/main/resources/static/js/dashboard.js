$(document).ready(function() {
    $.ajaxSetup({
        beforeSend: function(xhr) {
            const csrfToken = document.querySelector('meta[name="_csrf"]')?.content || 
                              document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1];
            const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content || 'X-XSRF-TOKEN';
            if (csrfToken) {
                xhr.setRequestHeader(csrfHeader, csrfToken);
            }
        }
    });
    
    loadCurrentUser();
    initTabs();
    startPingTimer();
});

let pingInterval;

function initTabs() {
    $(document).on('click', '.tab-btn', function() {
        const tabId = $(this).data('tab');
        
        $('.tab-btn').removeClass('active');
        $(this).addClass('active');
        
        $('.tab-content').removeClass('active');
        $('#' + tabId).addClass('active');
        
        if (tabId === 'adminUsers') {
            loadAllUsers();
            loadRoles();
            loadDeactivationSelects();
            loadDeactivations();
        } else if (tabId === 'activityLogs') {
            loadActivityLogs();
        } else if (tabId === 'rolesManagement') {
            loadRolesTable();
        } else if (tabId === 'verificationInfo') {
            loadVerificationInfo();
        }
    });
}

function startPingTimer() {
    ping();
    pingInterval = setInterval(ping, 60000);
}

function ping() {
    $.ajax({
        url: '/api/users/ping',
        method: 'POST',
        success: function(response) {
            if (response.deactivated) {
                clearInterval(pingInterval);
                alert('Your account has been deactivated. ' + (response.message || ''));
                window.location.href = '/login?deactivated=true&reason=' + encodeURIComponent(response.message || 'Account deactivated');
            }
        },
        error: function() {
            clearInterval(pingInterval);
        }
    });
}

function loadCurrentUser() {
    $.ajax({
        url: '/api/users/current',
        method: 'GET',
        success: function(user) {
            window.currentUser = user;
            
            $('#username').text(user.username);
            $('#userRole').text('Role: ' + (user.role ? user.role.name : 'N/A'));
            $('#infoUserId').text(user.userId);
            $('#infoUsername').text(user.username);
            $('#infoEmail').text(user.email);
            $('#infoStatus').html(
                user.verified 
                    ? '<span class="status-badge status-verified">Verified</span>'
                    : '<span class="status-badge status-pending">Pending</span>'
            );
            
            if (user.role && user.role.name !== 'ADMIN') {
                $('#infoEmailSent').text(user.verificationEmailSentAt ? new Date(user.verificationEmailSentAt).toLocaleString() : 'N/A');
                $('#infoVerifiedAt').text(user.verifiedAt ? new Date(user.verifiedAt).toLocaleString() : 'N/A');
                $('#infoVerifiedBy').text(user.verifiedBy || 'N/A');
            } else {
                $('#infoEmailSent').closest('.info-item').hide();
                $('#infoVerifiedAt').closest('.info-item').hide();
                $('#infoVerifiedBy').closest('.info-item').hide();
            }
            
            if (user.role && user.role.name === 'ADMIN') {
                $('#adminTabBtn').show();
                $('#rolesTabBtn').show();
                $('#activityTabBtn').show();
                $('#verificationTabBtn').show();
                loadAllUsers();
                loadRoles();
                loadDeactivations();
            }
        },
        error: function() {
            window.location.href = '/login';
        }
    });
}

function loadRoles() {
    $.ajax({
        url: '/api/admin/roles',
        method: 'GET',
        success: function(roles) {
            window.allRoles = roles;
        },
        error: function() {
            console.log('Failed to load roles');
        }
    });
}

function loadRolesTable() {
    $.ajax({
        url: '/api/admin/roles',
        method: 'GET',
        success: function(roles) {
            const tbody = $('#rolesTableBody');
            tbody.empty();
            
            if (roles.length === 0) {
                tbody.append('<tr><td colspan="4" style="text-align: center;">No roles found</td></tr>');
                return;
            }
            
            roles.forEach(function(role) {
                const defaultBadge = role.defaultRole 
                    ? '<span class="status-badge status-verified">Default</span>'
                    : '';
                
                const deleteBtn = role.defaultRole 
                    ? '' 
                    : '<button class="action-btn secondary" onclick="deleteRole(' + role.id + ')">Delete</button>';
                
                tbody.append(
                    '<tr>' +
                    '<td><strong>' + role.name + '</strong></td>' +
                    '<td>' + (role.description || 'N/A') + '</td>' +
                    '<td>' + defaultBadge + '</td>' +
                    '<td>' + deleteBtn + '</td>' +
                    '</tr>'
                );
            });
            
            // Also update default role select
            updateDefaultRoleSelect(roles);
        },
        error: function() {
            console.log('Failed to load roles');
        }
    });
}

function updateDefaultRoleSelect(roles) {
    const select = $('#defaultRoleSelect');
    select.empty();
    
    roles.forEach(function(role) {
        const selected = role.defaultRole ? ' selected' : '';
        select.append('<option value="' + role.name + '"' + selected + '>' + role.name + ' - ' + (role.description || 'No description') + '</option>');
    });
}

function setDefaultRole() {
    const roleName = $('#defaultRoleSelect').val();
    
    if (!roleName) {
        $('#defaultRoleMessage').text('Please select a role').addClass('error').removeClass('success');
        return;
    }
    
    // Create role with default=true (if doesn't exist) or update it
    const data = {
        name: roleName,
        description: '',
        defaultRole: true
    };
    
    $.ajax({
        url: '/api/admin/roles/set-default/' + encodeURIComponent(roleName),
        method: 'PUT',
        success: function() {
            $('#defaultRoleMessage').text('Default role set to: ' + roleName).addClass('success').removeClass('error');
            loadRolesTable();
            loadRoles();
        },
        error: function(xhr) {
            // If endpoint doesn't exist, create/update role
            $.ajax({
                url: '/api/admin/roles',
                method: 'POST',
                contentType: 'application/json',
                data: JSON.stringify(data),
                success: function() {
                    $('#defaultRoleMessage').text('Default role set to: ' + roleName).addClass('success').removeClass('error');
                    loadRolesTable();
                    loadRoles();
                },
                error: function(err) {
                    const error = err.responseJSON ? err.responseJSON.message : 'Failed to set default role';
                    $('#defaultRoleMessage').text(error).addClass('error').removeClass('success');
                }
            });
        }
    });
}

function createRole() {
    const name = $('#newRoleName').val().trim().toUpperCase();
    const description = $('#newRoleDescription').val().trim();
    const isDefault = $('#newRoleDefault').is(':checked');
    
    if (!name) {
        $('#roleMessage').text('Role name is required').addClass('error').removeClass('success');
        return;
    }
    
    if (!/^[A-Z][A-Z0-9_]*$/.test(name)) {
        $('#roleMessage').text('Role name must start with letter and contain only letters, numbers, underscores').addClass('error').removeClass('success');
        return;
    }
    
    const data = {
        name: name,
        description: description,
        defaultRole: isDefault
    };
    
    $.ajax({
        url: '/api/admin/roles',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function() {
            $('#roleMessage').text('Role created successfully!').addClass('success').removeClass('error');
            $('#newRoleName').val('');
            $('#newRoleDescription').val('');
            $('#newRoleDefault').prop('checked', false);
            loadRolesTable();
            loadRoles();
        },
        error: function(xhr) {
            const error = xhr.responseJSON ? xhr.responseJSON.message : 'Failed to create role';
            $('#roleMessage').text(error).addClass('error').removeClass('success');
        }
    });
}

function deleteRole(roleId) {
    if (!confirm('Are you sure you want to delete this role?')) {
        return;
    }
    
    $.ajax({
        url: '/api/admin/roles/' + roleId,
        method: 'DELETE',
        success: function() {
            loadRolesTable();
            loadRoles();
        },
        error: function(xhr) {
            const error = xhr.responseJSON ? xhr.responseJSON.message : 'Failed to delete role';
            alert(error);
        }
    });
}

function loadAllUsers() {
    $.ajax({
        url: '/api/admin/users',
        method: 'GET',
        success: function(users) {
            const tbody = $('#usersTableBody');
            tbody.empty();
            
            users.forEach(function(user) {
                const roleName = user.role ? user.role.name : 'N/A';
                const isAdmin = roleName === 'ADMIN';
                
                const roleBadge = isAdmin
                    ? '<span class="role-badge role-admin">Admin</span>'
                    : '<span class="role-badge role-user">' + roleName + '</span>';
                
                const statusBadge = user.verified
                    ? '<span class="status-badge status-verified">Verified</span>'
                    : '<span class="status-badge status-pending">Pending</span>';
                
                const verifyBtn = !user.verified
                    ? '<button class="action-btn primary" onclick="verifyUser(' + user.id + ')">Verify</button>'
                    : '';
                
                const assignRoleBtn = '<button class="action-btn secondary" onclick="openRoleModal(' + user.id + ', \'' + user.userId + '\', \'' + roleName + '\')">Assign Role</button>';
                
                tbody.append(
                    '<tr>' +
                    '<td>' + user.userId + '</td>' +
                    '<td>' + (user.username || 'N/A') + '</td>' +
                    '<td>' + user.email + '</td>' +
                    '<td>' + roleBadge + '</td>' +
                    '<td>' + statusBadge + '</td>' +
                    '<td>' + assignRoleBtn + ' ' + verifyBtn + '</td>' +
                    '</tr>'
                );
            });
        },
        error: function() {
            console.log('Failed to load users');
        }
    });
}

function loadDeactivationSelects() {
    $.ajax({
        url: '/api/admin/users',
        method: 'GET',
        success: function(users) {
            const deactivateSelect = $('#deactivateUserSelect');
            const activitySelect = $('#activityUserSelect');
            
            deactivateSelect.empty().append('<option value="">Select user...</option>');
            activitySelect.empty().append('<option value="">All users</option>');
            
            users.forEach(function(user) {
                if (user.userId !== 'admin') {
                    deactivateSelect.append('<option value="' + user.userId + '">' + user.userId + ' (' + (user.username || 'N/A') + ')</option>');
                }
                activitySelect.append('<option value="' + user.userId + '">' + user.userId + ' (' + (user.username || 'N/A') + ')</option>');
            });
        }
    });
}

function toggleReactivatesAt() {
    const isIndefinite = $('#indefiniteDeactivation').is(':checked');
    $('#reactivatesAt').prop('disabled', isIndefinite);
    if (isIndefinite) {
        $('#reactivatesAt').val('');
    }
}

function deactivateUser() {
    const userId = $('#deactivateUserSelect').val();
    const deactivatedAt = $('#deactivatedAt').val() || null;
    const reason = $('#deactivationReason').val();
    const isIndefinite = $('#indefiniteDeactivation').is(':checked');
    const reactivatesAt = isIndefinite ? null : ($('#reactivatesAt').val() || null);
    
    if (!userId) {
        alert('Please select a user');
        return;
    }
    
    if (!isIndefinite && !reactivatesAt) {
        alert('Please select a reactivation time or mark as indefinite');
        return;
    }
    
    const data = {
        userId: userId,
        deactivatedAt: deactivatedAt,
        reason: reason,
        reactivatesAt: reactivatesAt
    };
    
    $.ajax({
        url: '/api/admin/users/deactivate',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function() {
            alert('User deactivated successfully');
            $('#deactivateUserSelect').val('');
            $('#deactivatedAt').val('');
            $('#deactivationReason').val('');
            $('#reactivatesAt').val('');
            $('#indefiniteDeactivation').prop('checked', false);
            loadAllUsers();
            loadDeactivations();
        },
        error: function() {
            alert('Failed to deactivate user');
        }
    });
}

function reactivateUserById(deactivationId, userId) {
    if (!confirm('Are you sure you want to reactivate this user?')) {
        return;
    }
    
    $.ajax({
        url: '/api/admin/users/' + userId + '/reactivate',
        method: 'POST',
        success: function() {
            alert('User reactivated successfully');
            loadDeactivations();
            loadAllUsers();
        },
        error: function() {
            alert('Failed to reactivate user');
        }
    });
}

function loadDeactivations() {
    $.ajax({
        url: '/api/admin/deactivations',
        method: 'GET',
        success: function(deactivations) {
            const tbody = $('#deactivationsTableBody');
            tbody.empty();
            
            if (deactivations.length === 0) {
                tbody.append('<tr><td colspan="7" style="text-align: center;">No deactivation records</td></tr>');
                return;
            }
            
            deactivations.forEach(function(deact) {
                const deactivatedAt = deact.deactivatedAt ? new Date(deact.deactivatedAt).toLocaleString() : 'N/A';
                const reactivatesAt = deact.reactivatesAt ? new Date(deact.reactivatesAt).toLocaleString() : 'Indefinite';
                const isActive = deact.currentlyDeactivated;
                
                const statusBadge = isActive 
                    ? '<span class="status-badge status-pending">Active</span>'
                    : '<span class="status-badge status-verified">Expired</span>';
                
                const timeRemaining = deact.indefinite ? 'Indefinite' : deact.timeRemaining;
                const timeBadge = isActive 
                    ? '<span class="status-badge" style="background: #e8f4f8; color: #333;">' + timeRemaining + '</span>'
                    : '-';
                
                const actions = '<button class="action-btn primary" onclick="fullyReactivateUser(\'' + deact.userId + '\')">Full Reactivate</button> ' +
                               '<button class="action-btn secondary" onclick="deleteDeactivation(' + deact.id + ', \'' + deact.userId + '\')">Delete</button>';
                
                tbody.append(
                    '<tr>' +
                    '<td>' + deact.userId + '</td>' +
                    '<td>' + deactivatedAt + '</td>' +
                    '<td>' + reactivatesAt + '</td>' +
                    '<td>' + timeBadge + '</td>' +
                    '<td>' + (deact.reason || 'N/A') + '</td>' +
                    '<td>' + deact.deactivatedBy + '</td>' +
                    '<td>' + actions + '</td>' +
                    '</tr>'
                );
            });
        },
        error: function() {
            console.log('Failed to load deactivations');
        }
    });
}

function deleteDeactivation(deactivationId, userId) {
    if (!confirm('Are you sure you want to delete this deactivation record?')) {
        return;
    }
    
    $.ajax({
        url: '/api/admin/deactivations/' + deactivationId,
        method: 'DELETE',
        success: function() {
            alert('Deactivation record deleted successfully');
            loadDeactivations();
        },
        error: function(xhr) {
            const error = xhr.responseJSON ? xhr.responseJSON.message : 'Failed to delete deactivation';
            alert(error);
        }
    });
}

function fullyReactivateUser(userId) {
    if (!confirm('Are you sure you want to fully reactivate user ' + userId + '? This will delete ALL deactivation records for this user.')) {
        return;
    }
    
    $.ajax({
        url: '/api/admin/users/' + userId + '/deactivations',
        method: 'DELETE',
        success: function() {
            alert('User ' + userId + ' has been fully reactivated');
            loadDeactivations();
            loadAllUsers();
        },
        error: function(xhr) {
            const error = xhr.responseJSON ? xhr.responseJSON.message : 'Failed to reactivate user';
            alert(error);
        }
    });
}

function loadActivityLogs() {
    const userId = $('#activityUserSelect').val();
    let url = '/api/admin/activity-logs';
    
    if (userId) {
        url = '/api/admin/users/' + userId + '/activity-logs';
    }
    
    $.ajax({
        url: url,
        method: 'GET',
        success: function(logs) {
            const tbody = $('#activityTableBody');
            tbody.empty();
            
            if (logs.length === 0) {
                tbody.append('<tr><td colspan="4" style="text-align: center;">No activity logs found</td></tr>');
                return;
            }
            
            logs.forEach(function(log) {
                const activityBadge = getActivityBadge(log.activityType);
                const timestamp = new Date(log.timestamp).toLocaleString();
                
                tbody.append(
                    '<tr>' +
                    '<td>' + log.userId + '</td>' +
                    '<td>' + activityBadge + '</td>' +
                    '<td>' + (log.ipAddress || 'N/A') + '</td>' +
                    '<td>' + timestamp + '</td>' +
                    '</tr>'
                );
            });
        },
        error: function() {
            console.log('Failed to load activity logs');
        }
    });
}

function getActivityBadge(activityType) {
    const badges = {
        'LOGIN': '<span class="status-badge status-verified">Login</span>',
        'LOGOUT': '<span class="status-badge status-pending">Logout</span>',
        'LOGOUT_TIMEOUT': '<span class="status-badge" style="background: #e8f4f8; color: #666;">Timeout</span>',
        'LOGIN_FAILED': '<span class="status-badge" style="background: #f8d7da; color: #721c24;">Failed</span>',
        'LOGIN_DEACTIVATED': '<span class="status-badge" style="background: #721c24; color: #fff;">Deactivated</span>',
        'SESSION_PING': '<span class="status-badge" style="background: #e7e3ff; color: #5a3fd4;">Ping</span>'
    };
    return badges[activityType] || activityType;
}

function updateUsername() {
    const newUsername = $('#newUsername').val();
    
    if (!newUsername || newUsername.length < 2) {
        $('#updateMessage').text('Username must be at least 2 characters').addClass('error').removeClass('success');
        return;
    }
    
    $.ajax({
        url: '/api/users/name',
        method: 'PUT',
        contentType: 'application/json',
        data: JSON.stringify({ username: newUsername }),
        success: function(user) {
            $('#updateMessage').text('Username updated successfully!').addClass('success').removeClass('error');
            loadCurrentUser();
            $('#newUsername').val('');
        },
        error: function(xhr) {
            $('#updateMessage').text('Failed to update username').addClass('error').removeClass('success');
        }
    });
}

function changeRole(userId, newRoleName) {
    $.ajax({
        url: '/api/admin/users/' + userId + '/role',
        method: 'PUT',
        contentType: 'application/json',
        data: JSON.stringify({ roleName: newRoleName }),
        success: function() {
            loadAllUsers();
            if (userId === getCurrentUserId()) {
                loadCurrentUser();
            }
        },
        error: function() {
            alert('Failed to update role');
        }
    });
}

function verifyUser(userId) {
    $.ajax({
        url: '/api/admin/users/' + userId + '/verify',
        method: 'PUT',
        success: function() {
            loadAllUsers();
        },
        error: function() {
            alert('Failed to verify user');
        }
    });
}

function getCurrentUserId() {
    return $('#infoUserId').text();
}

let selectedUserIdForRole = null;

function openRoleModal(userId, userIdDisplay, currentRole) {
    selectedUserIdForRole = userId;
    $('#modalUserId').text(userIdDisplay);
    $('#modalMessage').text('').removeClass('success error');
    
    const roleSelect = $('#roleSelect');
    roleSelect.empty();
    
    if (window.allRoles && window.allRoles.length > 0) {
        window.allRoles.forEach(function(role) {
            const selected = role.name === currentRole ? ' selected' : '';
            roleSelect.append('<option value="' + role.name + '"' + selected + '>' + role.name + '</option>');
        });
    } else {
        roleSelect.append('<option value="USER">USER</option>');
        roleSelect.append('<option value="ADMIN">ADMIN</option>');
    }
    
    $('#roleModal').show();
}

function closeRoleModal() {
    $('#roleModal').hide();
    selectedUserIdForRole = null;
}

function saveRoleAssignment() {
    if (!selectedUserIdForRole) return;
    
    const newRole = $('#roleSelect').val();
    
    $.ajax({
        url: '/api/admin/users/' + selectedUserIdForRole + '/role',
        method: 'PUT',
        contentType: 'application/json',
        data: JSON.stringify({ roleName: newRole }),
        success: function() {
            $('#modalMessage').text('Role assigned successfully!').addClass('success').removeClass('error');
            loadAllUsers();
            if (selectedUserIdForRole === parseInt(getCurrentUserId()) || $('#infoUserId').text() === $('#modalUserId').text()) {
                loadCurrentUser();
            }
            setTimeout(closeRoleModal, 1000);
        },
        error: function(xhr) {
            const error = xhr.responseJSON ? xhr.responseJSON.message : 'Failed to assign role';
            $('#modalMessage').text(error).addClass('error').removeClass('success');
        }
    });
}

$('#roleSelect').on('keypress', function(e) {
    if (e.which === 13) {
        saveRoleAssignment();
    }
});

function openCreateUserModal() {
    $('#createUserMessage').text('').removeClass('success error');
    $('#createUserId').val('');
    $('#createUsername').val('');
    $('#createEmail').val('');
    $('#createPassword').val('');
    $('#createConfirmPassword').val('');
    $('#createSendEmail').prop('checked', false);
    
    const roleSelect = $('#createRoleSelect');
    roleSelect.empty();
    
    if (window.allRoles && window.allRoles.length > 0) {
        window.allRoles.forEach(function(role) {
            const selected = role.defaultRole ? ' selected' : '';
            roleSelect.append('<option value="' + role.name + '"' + selected + '>' + role.name + '</option>');
        });
    } else {
        roleSelect.append('<option value="USER">USER</option>');
    }
    
    $('#createUserModal').show();
}

function closeCreateUserModal() {
    $('#createUserModal').hide();
}

function createUser() {
    const userId = $('#createUserId').val().trim();
    const username = $('#createUsername').val().trim();
    const email = $('#createEmail').val().trim();
    const password = $('#createPassword').val();
    const confirmPassword = $('#createConfirmPassword').val();
    const roleName = $('#createRoleSelect').val();
    const sendEmail = $('#createSendEmail').is(':checked');
    
    if (!userId) {
        $('#createUserMessage').text('User ID is required').addClass('error').removeClass('success');
        return;
    }
    
    if (!/^[a-zA-Z0-9_]+$/.test(userId)) {
        $('#createUserMessage').text('User ID can only contain letters, numbers and underscores').addClass('error').removeClass('success');
        return;
    }
    
    if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        $('#createUserMessage').text('Valid email is required').addClass('error').removeClass('success');
        return;
    }
    
    if (!password || password.length < 8) {
        $('#createUserMessage').text('Password must be at least 8 characters').addClass('error').removeClass('success');
        return;
    }
    
    if (password !== confirmPassword) {
        $('#createUserMessage').text('Passwords do not match').addClass('error').removeClass('success');
        return;
    }
    
    const data = {
        userId: userId,
        username: username,
        email: email,
        password: password,
        confirmPassword: confirmPassword,
        roleName: roleName,
        sendEmail: sendEmail
    };
    
    $.ajax({
        url: '/api/admin/users/create',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function() {
            $('#createUserMessage').text('User created successfully!').addClass('success').removeClass('error');
            loadAllUsers();
            setTimeout(closeCreateUserModal, 1500);
        },
        error: function(xhr) {
            const error = xhr.responseJSON ? xhr.responseJSON.message : 'Failed to create user';
            $('#createUserMessage').text(error).addClass('error').removeClass('success');
        }
    });
}

$('#createUserModal input').on('keypress', function(e) {
    if (e.which === 13) {
        createUser();
    }
});

function loadVerificationInfo() {
    $.ajax({
        url: '/api/admin/users',
        method: 'GET',
        success: function(users) {
            const tbody = $('#verificationTableBody');
            tbody.empty();
            
            if (users.length === 0) {
                tbody.append('<tr><td colspan="7" style="text-align: center;">No users found</td></tr>');
                return;
            }
            
            users.forEach(function(user) {
                const statusBadge = user.verified
                    ? '<span class="status-badge status-verified">Verified</span>'
                    : '<span class="status-badge status-pending">Pending</span>';
                
                const emailSentAt = user.verificationEmailSentAt 
                    ? new Date(user.verificationEmailSentAt).toLocaleString() 
                    : 'N/A';
                
                const verifiedAt = user.verifiedAt 
                    ? new Date(user.verifiedAt).toLocaleString() 
                    : 'N/A';
                
                const verifiedBy = user.verifiedBy || 'N/A';
                
                const manualBadge = user.manuallyVerified
                    ? '<span class="status-badge" style="background: #fff3cd; color: #856404;">Manual</span>'
                    : (user.verified ? '<span class="status-badge status-verified">Email</span>' : '-');
                
                tbody.append(
                    '<tr>' +
                    '<td>' + user.userId + '</td>' +
                    '<td>' + user.email + '</td>' +
                    '<td>' + statusBadge + '</td>' +
                    '<td>' + emailSentAt + '</td>' +
                    '<td>' + verifiedAt + '</td>' +
                    '<td>' + verifiedBy + '</td>' +
                    '<td>' + manualBadge + '</td>' +
                    '</tr>'
                );
            });
        },
        error: function() {
            console.log('Failed to load verification info');
        }
    });
}
