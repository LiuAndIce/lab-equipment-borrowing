const byId = id => document.getElementById(id);
const order = byId('order');
let equipmentId;
let timeout;

function notify(message) {
  const notice = byId('notice');
  notice.textContent = message;
  notice.hidden = false;
  clearTimeout(timeout);
  timeout = setTimeout(() => notice.hidden = true, 4000);
}

function signedOut() {
  byId('loan').close();
  byId('desk').hidden = byId('logout').hidden = true;
  byId('welcome').hidden = false;
  byId('identity').textContent = '校园实验室设备借用';
  byId('equipment').replaceChildren();
  byId('records').replaceChildren();
  byId('filters').reset();
}

async function api(path, data) {
  const response = await fetch('/api/' + path, data === undefined ? {} : {
    method: 'POST', headers: {'Content-Type':'application/json', 'X-Requested-With':'lab-borrow'},
    body: JSON.stringify(data)
  });
  if (response.status === 401) signedOut();
  if (response.status === 429) throw Error('登录请求太多，请稍后再试');
  const body = await response.json();
  if (!body.success) throw Error(body.message);
  return body.data;
}

function element(tag, text, className = '') {
  const node = document.createElement(tag);
  node.className = className;
  node.textContent = text;
  return node;
}

function equipmentCard(item) {
  const card = element('article', '');
  const row = element('div', '', 'row');
  const button = element('button', {MAINTENANCE:'维护中', SCRAPPED:'已报废'}[item.status] || (item.availableQuantity ? '借用' : '借完'));
  button.disabled = item.status !== 'AVAILABLE' || !item.availableQuantity;
  button.onclick = () => {
    equipmentId = item.id;
    order.reset();
    order.elements.quantity.max = item.availableQuantity;
    const today = new Date(Date.now() + 8 * 3600000);
    order.elements.dueDate.min = today.toISOString().slice(0, 10);
    today.setUTCDate(today.getUTCDate() + 7);
    order.elements.dueDate.value = today.toISOString().slice(0, 10);
    byId('item').textContent = item.name;
    byId('loan').showModal();
  };
  row.append(`${item.availableQuantity} / ${item.totalQuantity} 在库`, button);
  card.append(element('small', item.assetNo), element('h3', item.name),
    element('p', `${item.room.name} · ${item.room.location}`), element('p', item.description || item.category), row);
  return card;
}

function recordRow(record) {
  const row = element('article', '', 'row');
  row.append(element('strong', record.equipmentName), `${record.borrowerName} · ${record.quantity} 件 · 应还 ${record.dueDate}`);
  if (record.status === 'RETURNED') {
    row.append('已归还');
  } else {
    const button = element('button', '归还');
    button.onclick = () => {
      if (confirm(`确认归还 ${record.quantity} 件${record.equipmentName}？`)) {
        run(button, async () => {
          await api(`borrows/${record.id}/return`, {});
          notify('已归还');
          await refresh();
        });
      }
    };
    row.append(button);
  }
  return row;
}

async function refresh() {
  const params = new URLSearchParams(new FormData(byId('filters')));
  const [items, records] = await Promise.all([api('equipments?' + params), api('borrows')]);
  const count = items.reduce((sum, item) => sum + (item.status === 'AVAILABLE' ? item.availableQuantity : 0), 0);
  byId('stock').textContent = `当前结果可借 ${count} 件`;
  byId('equipment').replaceChildren(...(items.length ? items.map(equipmentCard) : ['没有符合条件的设备']));
  byId('records').replaceChildren(...(records.length ? records.map(recordRow) : ['暂无借用记录']));
}

async function enter(user) {
  byId('identity').textContent = user.realName;
  byId('heading').textContent = user.role === 'ADMIN' ? '全部借用记录' : '我的借用记录';
  byId('welcome').hidden = true;
  byId('desk').hidden = byId('logout').hidden = false;
  await refresh();
}

async function run(button, action) {
  button.disabled = true;
  try { await action(); }
  catch (failure) {
    byId('loan').close();
    notify(failure.message);
  } finally { button.disabled = false; }
}

byId('login').onsubmit = event => {
  event.preventDefault();
  run(event.submitter, async () => {
    const user = await api('auth/login', Object.fromEntries(new FormData(event.target)));
    event.target.reset();
    await enter(user);
  });
};
byId('logout').onclick = () => run(byId('logout'), async () => {
  await api('auth/logout', {});
  signedOut();
});
byId('filters').onsubmit = event => {
  event.preventDefault();
  run(event.submitter, refresh);
};
byId('cancel').onclick = () => byId('loan').close();
order.onsubmit = event => {
  event.preventDefault();
  run(event.submitter, async () => {
    const data = Object.fromEntries(new FormData(order));
    await api('borrows', {...data, equipmentId, quantity:Number(data.quantity)});
    byId('loan').close();
    notify('借用成功');
    await refresh();
  });
};
api('auth/me').then(enter).catch(failure => {
  if (failure.message !== '请重新登录') notify(failure.message);
});
