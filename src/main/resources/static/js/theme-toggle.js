document.addEventListener('DOMContentLoaded', function() {
    console.log('Theme toggle script loaded');

    const lightModeBtn = document.getElementById('light-mode');
    const darkModeBtn = document.getElementById('dark-mode');
    const body = document.body;

    if (!lightModeBtn || !darkModeBtn) {
        console.error('Theme toggle buttons not found');
        return;
    }

    // Function to set theme
    function setTheme(theme) {
        if (theme === 'dark') {
            body.classList.add('dark-mode');
            darkModeBtn.classList.add('active');
            lightModeBtn.classList.remove('active');
        } else {
            body.classList.remove('dark-mode');
            lightModeBtn.classList.add('active');
            darkModeBtn.classList.remove('active');
        }
    }

    // Set theme from localStorage (default to dark)
    let currentTheme = localStorage.getItem('theme') || 'dark';
    setTheme(currentTheme);

    // Light mode button click
    lightModeBtn.addEventListener('click', function() {
        console.log('Light mode button clicked');
        currentTheme = 'light';
        localStorage.setItem('theme', currentTheme);
        setTheme(currentTheme);
    });

    // Dark mode button click
    darkModeBtn.addEventListener('click', function() {
        console.log('Dark mode button clicked');
        currentTheme = 'dark';
        localStorage.setItem('theme', currentTheme);
        setTheme(currentTheme);
    });
});