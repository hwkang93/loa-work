// 로스트아크 레이드 매니저 - 메인 JavaScript

// 페이지 로드 완료 시
document.addEventListener('DOMContentLoaded', function() {
    console.log('로스트아크 레이드 매니저 초기화 완료');

    // 툴팁 초기화
    initializeTooltips();

    // 현재 페이지 메뉴 활성화
    highlightActiveMenu();
});

// Bootstrap 툴팁 초기화
function initializeTooltips() {
    const tooltipTriggerList = document.querySelectorAll('[data-bs-toggle="tooltip"]');
    const tooltipList = [...tooltipTriggerList].map(tooltipTriggerEl => new bootstrap.Tooltip(tooltipTriggerEl));
}

// 현재 페이지 메뉴 활성화
function highlightActiveMenu() {
    const currentPath = window.location.pathname;
    const menuLinks = document.querySelectorAll('.sidebar .nav-link');

    menuLinks.forEach(link => {
        if (link.getAttribute('href') === currentPath) {
            link.classList.add('active');
        }
    });
}

// 로딩 스피너 표시
function showLoading() {
    const overlay = document.createElement('div');
    overlay.className = 'spinner-overlay';
    overlay.innerHTML = `
        <div class="spinner-border text-warning" role="status" style="width: 3rem; height: 3rem;">
            <span class="visually-hidden">Loading...</span>
        </div>
    `;
    overlay.id = 'loading-overlay';
    document.body.appendChild(overlay);
}

// 로딩 스피너 숨기기
function hideLoading() {
    const overlay = document.getElementById('loading-overlay');
    if (overlay) {
        overlay.remove();
    }
}

// 골드 포맷팅 (1000 -> 1,000)
function formatGold(amount) {
    return amount.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
}

// 날짜 포맷팅
function formatDate(dateString) {
    const date = new Date(dateString);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

// 주간 시작일 계산 (수요일 기준)
function getWeekStartDate(date = new Date()) {
    const dayOfWeek = date.getDay();
    const diff = dayOfWeek >= 3 ? dayOfWeek - 3 : dayOfWeek + 4;
    const weekStart = new Date(date);
    weekStart.setDate(date.getDate() - diff);
    weekStart.setHours(6, 0, 0, 0);
    return weekStart;
}

// 성공 알림
function showSuccess(message) {
    alert('✅ ' + message);
}

// 에러 알림
function showError(message) {
    alert('❌ ' + message);
}

// 확인 다이얼로그
function confirmAction(message) {
    return confirm(message);
}
