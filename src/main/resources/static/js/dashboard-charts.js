/**
 * RcmDashboard — fetches aggregate data from /api/v1/dashboard/summary (same
 * Spring Security session established by the OAuth2 Login / PKCE flow — no
 * separate bearer token needed for same-origin browser calls) and renders
 * Chart.js visualizations plus the KPI tiles shared by the Overview and
 * full Sales Dashboard pages.
 */
const RcmDashboard = (() => {

    const CURRENCY = new Intl.NumberFormat('en-US', {style: 'currency', currency: 'USD', maximumFractionDigits: 0});
    const NUMBER = new Intl.NumberFormat('en-US');

    const PALETTE = ['#0d6efd', '#2e8bff', '#00c2a8', '#ffb020', '#6f42c1', '#e2483d', '#20c997', '#fd7e14', '#0a4fa3', '#adb5bd'];

    async function fetchSummary(startDate, endDate) {
        const params = new URLSearchParams();
        if (startDate) params.set('startDate', startDate);
        if (endDate) params.set('endDate', endDate);
        const res = await fetch(`/api/v1/dashboard/summary?${params.toString()}`, {
            headers: {'Accept': 'application/json'}
        });
        if (!res.ok) {
            throw new Error(`Dashboard summary request failed: ${res.status}`);
        }
        return res.json();
    }

    function setKpis(data) {
        const revenueEl = document.getElementById('kpiRevenue');
        const ordersEl = document.getElementById('kpiOrders');
        const ticketEl = document.getElementById('kpiTicket');
        const lowStockEl = document.getElementById('kpiLowStock');
        if (revenueEl) revenueEl.textContent = CURRENCY.format(data.totalRevenue || 0);
        if (ordersEl) ordersEl.textContent = NUMBER.format(data.totalOrders || 0);
        if (ticketEl) ticketEl.textContent = CURRENCY.format(data.avgTicket || 0);
        if (lowStockEl) lowStockEl.textContent = NUMBER.format(data.lowInventoryCount || 0);
    }

    function renderRevenueTrend(canvasId, trend) {
        const el = document.getElementById(canvasId);
        if (!el) return;
        new Chart(el, {
            type: 'line',
            data: {
                labels: trend.map(p => p.date),
                datasets: [
                    {
                        label: 'Revenue ($)',
                        data: trend.map(p => p.revenue),
                        borderColor: '#0d6efd',
                        backgroundColor: 'rgba(13,110,253,0.12)',
                        fill: true,
                        tension: 0.3,
                        yAxisID: 'y'
                    },
                    {
                        label: 'Orders',
                        data: trend.map(p => p.orders),
                        borderColor: '#00c2a8',
                        backgroundColor: 'rgba(0,194,168,0.08)',
                        fill: false,
                        tension: 0.3,
                        yAxisID: 'y1'
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                interaction: {mode: 'index', intersect: false},
                scales: {
                    y: {position: 'left', title: {display: true, text: 'Revenue ($)'}},
                    y1: {position: 'right', grid: {drawOnChartArea: false}, title: {display: true, text: 'Orders'}}
                }
            }
        });
    }

    function renderRegionRevenue(canvasId, regionData) {
        const el = document.getElementById(canvasId);
        if (!el) return;
        new Chart(el, {
            type: 'doughnut',
            data: {
                labels: regionData.map(r => r.regionName),
                datasets: [{
                    data: regionData.map(r => r.revenue),
                    backgroundColor: PALETTE
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {legend: {position: 'bottom'}}
            }
        });
    }

    function renderTopRestaurants(canvasId, restaurants) {
        const el = document.getElementById(canvasId);
        if (!el) return;
        new Chart(el, {
            type: 'bar',
            data: {
                labels: restaurants.map(r => r.restaurantName),
                datasets: [{
                    label: 'Revenue ($)',
                    data: restaurants.map(r => r.revenue),
                    backgroundColor: '#0d6efd'
                }]
            },
            options: {
                indexAxis: 'y',
                responsive: true,
                maintainAspectRatio: false,
                plugins: {legend: {display: false}}
            }
        });
    }

    function renderTopMenuItems(canvasId, items) {
        const el = document.getElementById(canvasId);
        if (!el) return;
        new Chart(el, {
            type: 'bar',
            data: {
                labels: items.map(i => i.itemName),
                datasets: [{
                    label: 'Units Sold',
                    data: items.map(i => i.quantitySold),
                    backgroundColor: '#00c2a8'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {legend: {display: false}}
            }
        });
    }

    function renderPerformanceTable(restaurants) {
        const tbody = document.querySelector('#performanceTable tbody');
        if (!tbody) return;
        tbody.innerHTML = restaurants.map(r => `
            <tr>
                <td>${r.restaurantName}</td>
                <td>${r.regionName}</td>
                <td class="text-end">${CURRENCY.format(r.revenue || 0)}</td>
                <td class="text-end">${NUMBER.format(r.orders || 0)}</td>
                <td class="text-end">${CURRENCY.format(r.avgTicket || 0)}</td>
            </tr>
        `).join('');
    }

    async function loadOverview() {
        try {
            const data = await fetchSummary();
            setKpis(data);
            renderRevenueTrend('revenueTrendChart', data.revenueTrend);
            renderRegionRevenue('regionRevenueChart', data.revenueByRegion);
        } catch (e) {
            console.error(e);
        }
    }

    async function loadFullDashboard(startDate, endDate) {
        try {
            const data = await fetchSummary(startDate, endDate);
            setKpis(data);
            renderRevenueTrend('revenueTrendChart', data.revenueTrend);
            renderRegionRevenue('regionRevenueChart', data.revenueByRegion);
            renderTopRestaurants('topRestaurantsChart', data.topRestaurants);
            renderTopMenuItems('topMenuItemsChart', data.topMenuItems);
            renderPerformanceTable(data.topRestaurants);
        } catch (e) {
            console.error(e);
        }

        const form = document.getElementById('dateRangeForm');
        if (form && !form.dataset.bound) {
            form.dataset.bound = 'true';
            form.addEventListener('submit', (evt) => {
                evt.preventDefault();
                const start = document.getElementById('startDate').value;
                const end = document.getElementById('endDate').value;
                document.querySelectorAll('canvas').forEach(c => {
                    const chart = Chart.getChart(c);
                    if (chart) chart.destroy();
                });
                loadFullDashboard(start || undefined, end || undefined);
            });
        }
    }

    return {loadOverview, loadFullDashboard};
})();
