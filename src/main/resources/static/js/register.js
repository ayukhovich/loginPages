$(document).ready(function() {
    const config = window.APP_CONFIG || {};
    const passwordMinLength = config.passwordMinLength || 8;
    const passwordMaxLength = config.passwordMaxLength || 128;
    
    $('#registerForm').on('submit', function(e) {
        let isValid = true;
        
        const userId = $('#userId').val();
        const username = $('#username').val();
        const email = $('#email').val();
        const password = $('#password').val();
        const confirmPassword = $('#confirmPassword').val();
        
        $('.error-message').text('');
        $('input').removeClass('error');
        
        if (userId.length < 3 || userId.length > 50) {
            $('#userIdError').text('User ID must be between 3 and 50 characters');
            $('#userId').addClass('error');
            isValid = false;
        }
        
        if (!/^[a-zA-Z0-9_]+$/.test(userId)) {
            $('#userIdError').text('User ID can only contain letters, numbers, and underscores');
            $('#userId').addClass('error');
            isValid = false;
        }
        
        if (username.length < 2 || username.length > 100) {
            $('#usernameError').text('Username must be between 2 and 100 characters');
            $('#username').addClass('error');
            isValid = false;
        }
        
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            $('#emailError').text('Please enter a valid email address');
            $('#email').addClass('error');
            isValid = false;
        }
        
        if (password.length < passwordMinLength) {
            $('#passwordError').text('Password must be at least ' + passwordMinLength + ' characters');
            $('#password').addClass('error');
            isValid = false;
        }
        
        if (password.length > passwordMaxLength) {
            $('#passwordError').text('Password must not exceed ' + passwordMaxLength + ' characters');
            $('#password').addClass('error');
            isValid = false;
        }
        
        if (password !== confirmPassword) {
            $('#confirmPasswordError').text('Passwords do not match');
            $('#confirmPassword').addClass('error');
            isValid = false;
        }
        
        if (!isValid) {
            e.preventDefault();
        }
    });
});
