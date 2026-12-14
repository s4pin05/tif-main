import { useEffect, useState } from "react";

function getCookie(name) {
  const match = document.cookie.match(new RegExp("(?:^|; )" + name + "=([^;]*)"));
  return match ? decodeURIComponent(match[1]) : null;
}

export default function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(false);
  const [retryCount, setRetryCount] = useState(0);
  const loginError = new URLSearchParams(window.location.search).get("error");

  useEffect(() => {
    const controller = new AbortController();
    let active = true;
    const timeoutId = window.setTimeout(() => controller.abort(), 60000);

    setLoading(true);
    setLoadError(false);
    fetch("/api/me", { credentials: "include", signal: controller.signal })
      .then((res) => {
        if (res.status === 401) return null;
        if (!res.ok) throw new Error(`Request failed with status ${res.status}`);
        return res.json();
      })
      .then((currentUser) => {
        if (active) setUser(currentUser);
      })
      .catch(() => {
        if (active) {
          setUser(null);
          setLoadError(true);
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
      window.clearTimeout(timeoutId);
      controller.abort();
    };
  }, [retryCount]);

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

  if (loadError) {
    return (
      <main className="card">
        <h1>Servicio no disponible</h1>
        <p className="error">No se pudo conectar con el servidor. Puede estar iniciando o fuera de servicio.</p>
        <button className="btn" onClick={() => setRetryCount((count) => count + 1)}>
          Reintentar
        </button>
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
