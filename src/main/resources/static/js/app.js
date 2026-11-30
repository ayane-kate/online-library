const page = document.body.dataset.page;

function toast(message) {
    const node = document.getElementById("toast");
    if (!node) return;
    node.hidden = false;
    node.textContent = message;
    clearTimeout(toast.timer);
    toast.timer = setTimeout(() => {
        node.hidden = true;
    }, 2600);
}

async function api(url, options = {}) {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        ...options
    });
    const data = await response.json().catch(() => ({}));
    if (response.status === 401) {
        location.href = "/login";
        throw new Error(data.message || "请先登录");
    }
    if (!response.ok) {
        throw new Error(data.message || "请求失败");
    }
    return data;
}

function today() {
    const date = new Date();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return `${date.getFullYear()}-${month}-${day}`;
}

document.getElementById("logout")?.addEventListener("click", async () => {
    await api("/api/auth/logout", { method: "POST" });
    location.href = "/login";
});

if (page === "login") {
    document.getElementById("login-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = new FormData(event.target);
        try {
            await api("/api/auth/login", {
                method: "POST",
                body: JSON.stringify({
                    username: form.get("username"),
                    password: form.get("password")
                })
            });
            location.href = "/books";
        } catch (error) {
            toast(error.message);
        }
    });
}

if (page === "register") {
    document.getElementById("register-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = new FormData(event.target);
        try {
            await api("/api/auth/register", {
                method: "POST",
                body: JSON.stringify({
                    username: form.get("username"),
                    password: form.get("password"),
                    displayName: form.get("displayName")
                })
            });
            location.href = "/books";
        } catch (error) {
            toast(error.message);
        }
    });
}

if (page === "books") {
    const grid = document.getElementById("grid");
    const stats = document.getElementById("stats");
    const dialog = document.getElementById("editor");
    const form = document.getElementById("book-form");
    const q = document.getElementById("q");
    const category = document.getElementById("category");

    function markNav() {
        document.querySelector('.sider-nav a[href="/books"]')?.setAttribute("aria-current", "page");
    }

    async function load() {
        const params = new URLSearchParams();
        if (q.value.trim()) params.set("q", q.value.trim());
        if (category.value) params.set("category", category.value);
        const books = await api("/api/books?" + params.toString());
        const available = books.reduce((sum, book) => sum + book.availableCopies, 0);
        stats.textContent = `${books.length} 本在列，当前可借 ${available} 册`;
        grid.replaceChildren();
        if (!books.length) {
            grid.append(Object.assign(document.createElement("p"), { className: "empty", textContent: "没有匹配的图书。" }));
            return;
        }
        books.forEach((book) => grid.append(card(book)));
    }

    function card(book) {
        const node = document.createElement("article");
        node.className = "card";
        const tag = document.createElement("span");
        tag.className = "tag";
        tag.textContent = book.category;
        const title = document.createElement("h3");
        title.textContent = book.title;
        const meta = document.createElement("p");
        meta.className = "meta";
        meta.textContent = `${book.author} · ${book.isbn || "无 ISBN"}`;
        const stock = document.createElement("p");
        stock.className = "stock";
        stock.textContent = `可借 ${book.availableCopies} / ${book.totalCopies}`;
        const desc = document.createElement("p");
        desc.className = "desc";
        desc.textContent = book.description || "暂无简介";
        const actions = document.createElement("div");
        actions.className = "card-actions";
        const borrow = document.createElement("button");
        borrow.className = "primary";
        borrow.type = "button";
        borrow.textContent = "借阅";
        borrow.disabled = book.availableCopies <= 0;
        borrow.addEventListener("click", async () => {
            try {
                await api("/api/borrows", { method: "POST", body: JSON.stringify({ bookId: book.id }) });
                toast("借阅成功，14 天后到期");
                await load();
            } catch (error) {
                toast(error.message);
            }
        });
        const edit = document.createElement("button");
        edit.className = "ghost";
        edit.type = "button";
        edit.textContent = "编辑";
        edit.addEventListener("click", () => openEditor(book));
        const remove = document.createElement("button");
        remove.className = "danger";
        remove.type = "button";
        remove.textContent = "删除";
        remove.addEventListener("click", async () => {
            if (!confirm(`删除《${book.title}》？`)) return;
            try {
                await api("/api/books/" + book.id, { method: "DELETE" });
                toast("已删除");
                await load();
            } catch (error) {
                toast(error.message);
            }
        });
        actions.append(borrow, edit, remove);
        node.append(tag, title, meta, stock, desc, actions);
        return node;
    }

    function openEditor(book) {
        form.reset();
        document.getElementById("editor-title").textContent = book ? "编辑图书" : "新增图书";
        form.elements.id.value = book ? book.id : "";
        if (book) {
            form.elements.title.value = book.title;
            form.elements.author.value = book.author;
            form.elements.isbn.value = book.isbn || "";
            form.elements.category.value = book.category;
            form.elements.totalCopies.value = book.totalCopies;
            form.elements.description.value = book.description || "";
        }
        dialog.showModal();
    }

    document.getElementById("open-create").addEventListener("click", () => openEditor(null));
    document.getElementById("close-editor").addEventListener("click", () => dialog.close());
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const data = new FormData(form);
        const payload = {
            title: data.get("title"),
            author: data.get("author"),
            isbn: data.get("isbn"),
            category: data.get("category"),
            totalCopies: Number(data.get("totalCopies")),
            description: data.get("description")
        };
        const id = data.get("id");
        try {
            await api(id ? "/api/books/" + id : "/api/books", {
                method: id ? "PUT" : "POST",
                body: JSON.stringify(payload)
            });
            dialog.close();
            toast("已保存");
            await load();
        } catch (error) {
            toast(error.message);
        }
    });
    let timer;
    const reload = () => {
        clearTimeout(timer);
        timer = setTimeout(() => load().catch((error) => toast(error.message)), 200);
    };
    q.addEventListener("input", reload);
    category.addEventListener("change", reload);
    markNav();
    load().catch((error) => toast(error.message));
}

if (page === "borrows") {
    document.querySelector('.sider-nav a[href="/borrows"]')?.setAttribute("aria-current", "page");
    const list = document.getElementById("loan-list");

    async function load() {
        const rows = await api("/api/borrows");
        list.replaceChildren();
        if (!rows.length) {
            list.append(Object.assign(document.createElement("p"), { className: "empty", textContent: "还没有借阅记录。" }));
            return;
        }
        rows.forEach((row) => list.append(item(row)));
    }

    function item(row) {
        const node = document.createElement("article");
        node.className = "loan";
        const main = document.createElement("div");
        const title = document.createElement("strong");
        title.textContent = row.bookTitle;
        const when = document.createElement("p");
        when.className = "meta";
        when.textContent = `借出 ${row.borrowedAt}`;
        main.append(title, when);
        const due = document.createElement("p");
        const overdue = row.status === "BORROWED" && row.dueAt < today();
        due.className = overdue ? "overdue" : "meta";
        due.textContent = row.status === "RETURNED"
            ? `已于 ${row.returnedAt} 归还`
            : `应还 ${row.dueAt}${overdue ? " · 已逾期" : ""}`;
        node.append(main, due);
        if (row.status === "BORROWED") {
            const button = document.createElement("button");
            button.className = "primary";
            button.type = "button";
            button.textContent = "归还";
            button.addEventListener("click", async () => {
                try {
                    await api(`/api/borrows/${row.id}/return`, { method: "POST" });
                    toast("已归还");
                    await load();
                } catch (error) {
                    toast(error.message);
                }
            });
            node.append(button);
        } else {
            const done = document.createElement("span");
            done.className = "ok";
            done.textContent = "已归还";
            node.append(done);
        }
        return node;
    }

    load().catch((error) => toast(error.message));
}
