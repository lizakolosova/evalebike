document.addEventListener('DOMContentLoaded', function() {
    console.log('Theme toggle script loaded');

    const toggleButton = document.getElementById('theme-toggle');
    if (!toggleButton) {
        console.error('Theme toggle button not found');
        return;
    }

    const toggleIcon = toggleButton.querySelector('i');
    const body = document.body;

    // Function to set theme
    function setTheme(theme) {
        if (theme === 'dark') {
            body.classList.add('dark-mode');
            if (toggleIcon) {
                toggleIcon.classList.remove('fa-moon');
                toggleIcon.classList.add('fa-sun');
            }
        } else {
            body.classList.remove('dark-mode');
            if (toggleIcon) {
                toggleIcon.classList.remove('fa-sun');
                toggleIcon.classList.add('fa-moon');
            }
        }
    }

    // Set dark mode as default
    let currentTheme = localStorage.getItem('theme') || 'dark';
    setTheme(currentTheme);

    // Toggle theme on button click
    toggleButton.addEventListener('click', function() {
        console.log('Toggle button clicked');

        // Toggle the theme
        if (body.classList.contains('dark-mode')) {
            currentTheme = 'light';
        } else {
            currentTheme = 'dark';
        }

        localStorage.setItem('theme', currentTheme);
        setTheme(currentTheme);
    });
});