import { useEffect, useState } from "react";

function getCookie(name) {
  const match = document.cookie.match(new RegExp("(?:^|; )" + name + "=([^;]*)"));
  return match ? decodeURIComponent(match[1]) : null;
}

const PROVIDER_LABELS = {
  google: "Continuar con Google",
  github: "Continuar con GitHub",
};

export default function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(false);
  const [retryCount, setRetryCount] = useState(0);
  // Si el backend no responde esta lista se ignora; los botones se muestran igual.
  const [providers, setProviders] = useState(["google", "github"]);
  const loginError = new URLSearchParams(window.location.search).get("error");
  const loginDetail = new URLSearchParams(window.location.search).get("detail");

  useEffect(() => {
    fetch("/api/public/providers", { credentials: "include" })
      .then((res) => (res.ok ? res.json() : null))
      .then((data) => {
        if (data && Array.isArray(data.providers)) setProviders(data.providers);
      })
      .catch(() => {});
  }, []);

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
        {loginDetail && <p className="muted">Detalle: {loginDetail}</p>}
        {providers.length === 0 && (
          <p className="error">
            No hay proveedores OAuth configurados. Definí GH_CLIENT_ID y/o GOOGLE_CLIENT_ID en el backend.
          </p>
        )}
        {providers.map((provider) => (
          // Navegación completa (no fetch): el flujo OAuth2 necesita redirecciones del navegador
          <a key={provider} className={`btn ${provider}`} href={`/auth/${provider}`}>
            {PROVIDER_LABELS[provider] ?? `Continuar con ${provider}`}
          </a>
        ))}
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
