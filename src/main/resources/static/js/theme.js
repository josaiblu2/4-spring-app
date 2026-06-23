(function () {
	const root = document.documentElement;

	function getSavedTheme() {
		return localStorage.getItem('theme') === 'dark' ? 'dark' : 'light';
	}

	function getCurrentTheme() {
		return root.classList.contains('dark') ? 'dark' : 'light';
	}

	function updateToggle(theme) {
		const themeToggle = document.getElementById('theme-toggle');
		const themeToggleIcon = document.getElementById('theme-toggle-icon');
		const themeToggleLabel = document.getElementById('theme-toggle-label');
		const isDark = theme === 'dark';

		if (themeToggle) {
			themeToggle.setAttribute('aria-pressed', String(isDark));
		}

		if (themeToggleIcon) {
			themeToggleIcon.textContent = isDark ? 'Luna' : 'Sol';
		}

		if (themeToggleLabel) {
			themeToggleLabel.textContent = isDark ? 'Oscuro' : 'Claro';
		}
	}

	function applyTheme(theme) {
		const isDark = theme === 'dark';

		root.classList.toggle('dark', isDark);
		localStorage.setItem('theme', theme);
		updateToggle(theme);
	}

	function initializeTheme() {
		applyTheme(getSavedTheme());
	}

	if (document.readyState === 'loading') {
		document.addEventListener('DOMContentLoaded', initializeTheme);
	} else {
		initializeTheme();
	}

	document.addEventListener('click', function (event) {
		const themeToggle = event.target.closest('#theme-toggle');

		if (!themeToggle) {
			return;
		}

		applyTheme(getCurrentTheme() === 'dark' ? 'light' : 'dark');
	});
})();
