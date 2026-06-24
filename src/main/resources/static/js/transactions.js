(function () {
	function isDarkTheme() {
		return document.documentElement.classList.contains('dark');
	}

	function confirmWithBrowser(form) {
		if (window.confirm('Confirma que deseas eliminar esta transaccion. Esta accion no se puede deshacer.')) {
			form.submit();
		}
	}

	function confirmWithSweetAlert(form) {
		const darkTheme = isDarkTheme();
		const description = form.dataset.description || 'esta transaccion';

		Swal.fire({
			title: 'Eliminar transaccion',
			text: 'Se eliminara "' + description + '". Esta accion no se puede deshacer.',
			icon: 'warning',
			showCancelButton: true,
			confirmButtonText: 'Eliminar',
			cancelButtonText: 'Cancelar',
			reverseButtons: true,
			focusCancel: true,
			background: darkTheme ? '#0f172a' : '#ffffff',
			color: darkTheme ? '#e2e8f0' : '#0f172a',
			confirmButtonColor: darkTheme ? '#67e8f9' : '#1e3a8a',
			cancelButtonColor: darkTheme ? '#475569' : '#64748b',
			customClass: {
				popup: 'rounded-xl shadow-xl',
				confirmButton: darkTheme ? 'text-slate-950' : '',
				cancelButton: 'font-semibold'
			}
		}).then(function (result) {
			if (result.isConfirmed) {
				form.submit();
			}
		});
	}

	document.addEventListener('submit', function (event) {
		const form = event.target.closest('.js-delete-transaction-form');

		if (!form) {
			return;
		}

		event.preventDefault();

		if (typeof Swal === 'undefined') {
			confirmWithBrowser(form);
			return;
		}

		confirmWithSweetAlert(form);
	});
})();
