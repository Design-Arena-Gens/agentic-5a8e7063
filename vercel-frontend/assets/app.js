const cakes = [
  {
    id: 101,
    name: 'Classic Chocolate Truffle',
    flavor: 'Chocolate',
    occasion: 'Birthday',
    price: 38,
    rating: 4.9,
    image: 'https://images.unsplash.com/photo-1605807646983-377bc5a76493?auto=format&fit=crop&w=800&q=80'
  },
  {
    id: 102,
    name: 'Strawberry Fields',
    flavor: 'Vanilla',
    occasion: 'Anniversary',
    price: 45,
    rating: 4.8,
    image: 'https://images.unsplash.com/photo-1576618148400-f54bed99fcfd?auto=format&fit=crop&w=800&q=80'
  },
  {
    id: 103,
    name: 'Velvet Rose',
    flavor: 'Red Velvet',
    occasion: 'Engagement',
    price: 52,
    rating: 5.0,
    image: 'https://images.unsplash.com/photo-1558301211-0d8c8ddee6ec?auto=format&fit=crop&w=800&q=80'
  },
  {
    id: 104,
    name: 'Citrus Sunshine',
    flavor: 'Lemon',
    occasion: 'Bridal Shower',
    price: 36,
    rating: 4.7,
    image: 'https://images.unsplash.com/photo-1586788680434-20c6be2e42c9?auto=format&fit=crop&w=800&q=80'
  }
];

const orders = [
  { id: 'SO-1427', customer: 'Amelia Watson', status: 'Pending', total: 86.00 },
  { id: 'SO-1426', customer: 'Lee Chang', status: 'In Progress', total: 134.00 },
  { id: 'SO-1425', customer: 'Rita Gomez', status: 'Delivered', total: 58.00 }
];

const state = {
  search: '',
  sort: 'recommended',
  builder: JSON.parse(localStorage.getItem('cake-builder') || 'null'),
};

const cakeGrid = document.getElementById('cakeGrid');
const searchInput = document.getElementById('searchInput');
const sortSelect = document.getElementById('sortSelect');
const builderForm = document.getElementById('builderForm');
const builderSummary = document.getElementById('builderSummary');
const adminOrders = document.getElementById('adminOrders');
const ordersTotal = document.getElementById('ordersTotal');
const revenueTotal = document.getElementById('revenueTotal');
const customerTotal = document.getElementById('customerTotal');

function renderCakes() {
  if (!cakeGrid) return;
  const filtered = cakes
    .filter(cake => cake.name.toLowerCase().includes(state.search) || cake.flavor.toLowerCase().includes(state.search));
  let sorted = [...filtered];
  if (state.sort === 'priceAsc') sorted.sort((a, b) => a.price - b.price);
  if (state.sort === 'priceDesc') sorted.sort((a, b) => b.price - a.price);
  cakeGrid.innerHTML = sorted.map(cake => `
    <div class="col-md-6 col-lg-3">
      <div class="card h-100">
        <img src="${cake.image}" class="card-img-top" alt="${cake.name}">
        <div class="card-body d-flex flex-column">
          <span class="badge bg-warning text-dark align-self-start mb-2">${cake.occasion}</span>
          <h3 class="h5">${cake.name}</h3>
          <p class="text-muted small mb-3">${cake.flavor} • Rated ${cake.rating.toFixed(1)}</p>
          <div class="mt-auto d-flex justify-content-between align-items-center">
            <span class="fw-semibold">$${cake.price.toFixed(2)}</span>
            <button class="btn btn-outline-primary btn-sm" onclick="mockAddToCart(${cake.id})">Add to Cart</button>
          </div>
        </div>
      </div>
    </div>
  `).join('');
}

function renderAdmin() {
  if (!adminOrders) return;
  adminOrders.innerHTML = orders.map(order => `
    <tr>
      <td>${order.id}</td>
      <td>${order.customer}</td>
      <td><span class="badge badge-status bg-${order.status === 'Delivered' ? 'success' : order.status === 'In Progress' ? 'info' : 'warning'}">${order.status}</span></td>
      <td>$${order.total.toFixed(2)}</td>
    </tr>
  `).join('');
  ordersTotal.textContent = orders.length;
  const revenue = orders.reduce((sum, order) => sum + order.total, 0);
  revenueTotal.textContent = `$${revenue.toFixed(2)}`;
  customerTotal.textContent = new Set(orders.map(order => order.customer)).size;
}

function mockAddToCart(id) {
  const cake = cakes.find(c => c.id === id);
  if (!cake) return;
  const message = `${cake.name} added to your session cart.`;
  const toast = document.createElement('div');
  toast.className = 'toast align-items-center text-bg-dark border-0 position-fixed top-0 end-0 m-3 show';
  toast.setAttribute('role', 'status');
  toast.innerHTML = `
    <div class="d-flex">
      <div class="toast-body">${message}</div>
      <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
    </div>
  `;
  document.body.appendChild(toast);
  setTimeout(() => toast.remove(), 3000);
}

function handleBuilderSubmit(event) {
  event.preventDefault();
  if (!builderForm.checkValidity()) {
    builderForm.classList.add('was-validated');
    return;
  }
  const formData = new FormData(builderForm);
  const payload = Object.fromEntries(formData.entries());
  state.builder = payload;
  localStorage.setItem('cake-builder', JSON.stringify(payload));
  builderSummary.classList.remove('d-none');
  builderSummary.innerHTML = `
    <strong>Custom cake saved!</strong><br>
    ${payload.size} ${payload.flavor} cake for ${payload.occasion} on ${payload.date}. Budget $${payload.budget}.
  `;
}

function restoreBuilder() {
  if (!state.builder) return;
  Object.entries(state.builder).forEach(([key, value]) => {
    const field = builderForm.elements[key];
    if (field) field.value = value;
  });
  builderSummary.classList.remove('d-none');
  builderSummary.innerHTML = `
    <strong>Custom cake saved!</strong><br>
    ${state.builder.size} ${state.builder.flavor} cake for ${state.builder.occasion} on ${state.builder.date}. Budget $${state.builder.budget}.
  `;
}

if (searchInput) {
  searchInput.addEventListener('input', (e) => {
    state.search = e.target.value.toLowerCase();
    renderCakes();
  });
}
if (sortSelect) {
  sortSelect.addEventListener('change', (e) => {
    state.sort = e.target.value;
    renderCakes();
  });
}
if (builderForm) {
  builderForm.addEventListener('submit', handleBuilderSubmit);
}

renderCakes();
renderAdmin();
restoreBuilder();
