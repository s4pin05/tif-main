import { useEffect, useState } from "react";

function getCookie(name) {
  const match = document.cookie.match(new RegExp("(?:^|; )" + name + "=([^;]*)"));
  return match ? decodeURIComponent(match[1]) : null;
}

export default function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const loginError = new URLSearchParams(window.location.search).get("error");

  useEffect(() => {
    fetch("/api/me", { credentials: "include" })
      .then((res) => (res.ok ? res.json() : null))
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false));
  }, []);

  async function logout() {
    await fetch("/api/logout", {
      method: "POST",
      credentials: "include",
      headers: { "X-XSRF-TOKEN": getCookie("XSRF-TOKEN") ?? "" },
    });
    setUser(null);
  }

  if (loading) {
    return (
      <main className="card">
        <p className="muted">Cargando…</p>
      </main>
    );
  }

  if (!user) {
    return (
      <main className="card">
        <h1>Iniciá sesión</h1>
        <p className="muted">Elegí un proveedor para continuar.</p>
        {loginError && <p className="error">No se pudo iniciar sesión. Probá de nuevo.</p>}
        {/* Navegación completa (no fetch): el flujo OAuth2 necesita redirecciones del navegador */}
        <a className="btn google" href="/oauth2/authorization/google">
          Continuar con Google
        </a>
        <a className="btn github" href="/oauth2/authorization/github">
          Continuar con GitHub
        </a>
      </main>
    );
  }

  return (
    <main className="card">
      {user.avatar && <img className="avatar" src={user.avatar} alt="" referrerPolicy="no-referrer" />}
      <h1>Hola, {user.name ?? "usuario"}</h1>
      <p className="muted">
        {user.email ?? "Sin email público"} · vía {user.provider}
      </p>
      <button className="btn" onClick={logout}>
        Cerrar sesión
      </button>
    </main>
  );
}
