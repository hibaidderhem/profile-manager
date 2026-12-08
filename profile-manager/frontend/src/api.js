// All calls to the Spring backend: REST (Jersey, /api/...) and GraphQL (/graphql).
const BASE = import.meta.env.VITE_API_URL || "http://localhost:8080";

export const tokenStore = {
  get: () => localStorage.getItem("token"),
  set: (t) => localStorage.setItem("token", t),
  clear: () => localStorage.removeItem("token"),
};

let onUnauthorized = () => {};
export const setUnauthorizedHandler = (fn) => (onUnauthorized = fn);

function authHeaders(extra = {}) {
  const t = tokenStore.get();
  return t ? { ...extra, Authorization: `Bearer ${t}` } : extra;
}

async function request(path, { method = "GET", body } = {}) {
  const headers = authHeaders({ Accept: "application/json", ...(body ? { "Content-Type": "application/json" } : {}) });
  const res = await fetch(`${BASE}/api${path}`, { method, headers, body: body ? JSON.stringify(body) : undefined });
  if (res.status === 401 && tokenStore.get()) onUnauthorized(); // expired or invalid token
  if (res.status === 204) return null;
  const data = await res.json().catch(() => null);
  if (!res.ok) {
    throw new Error(data?.error || (res.status === 403 ? "You do not have the right to do this." : `Request failed (${res.status})`));
  }
  return data;
}

export async function gql(query, variables = {}) {
  const res = await fetch(`${BASE}/graphql`, {
    method: "POST",
    headers: authHeaders({ "Content-Type": "application/json" }),
    body: JSON.stringify({ query, variables }),
  });
  if (res.status === 401) {
    onUnauthorized();
    throw new Error("Your session has expired. Sign in again.");
  }
  const json = await res.json();
  if (json.errors?.length) throw new Error(json.errors[0].message);
  return json.data;
}

// ---- REST (Jersey) ----
export const api = {
  login: (username, password) => request("/auth/login", { method: "POST", body: { username, password } }),
  register: (data) => request("/auth/register", { method: "POST", body: data }),
  me: () => request("/auth/me"),
  myProfile: () => request("/profiles/me"),
  updateMyProfile: (data) => request("/profiles/me", { method: "PUT", body: data }),
  profiles: () => request("/profiles"),
  roles: () => request("/roles"),
  permissions: () => request("/roles/permissions"),
  createRole: (data) => request("/roles", { method: "POST", body: data }),
  deleteRole: (id) => request(`/roles/${id}`, { method: "DELETE" }),
};

// ---- GraphQL (user management) ----
const USER_FIELDS = `id username email enabled createdAt roles { name } profile { firstName lastName phone }`;

export const usersGql = {
  list: () => gql(`query { users { ${USER_FIELDS} } }`).then((d) => d.users),
  create: (input) =>
    gql(`mutation($input: UserInput!) { createUser(input: $input) { ${USER_FIELDS} } }`, { input }).then((d) => d.createUser),
  setEnabled: (id, enabled) =>
    gql(`mutation($id: ID!, $enabled: Boolean!) { setUserEnabled(id: $id, enabled: $enabled) { id enabled } }`, { id, enabled }),
  assignRoles: (id, roles) =>
    gql(`mutation($id: ID!, $roles: [String!]!) { assignRoles(id: $id, roles: $roles) { id roles { name } } }`, { id, roles }),
  remove: (id) => gql(`mutation($id: ID!) { deleteUser(id: $id) }`, { id }),
};
