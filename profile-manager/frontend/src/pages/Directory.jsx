import { useEffect, useState } from "react";
import { api } from "../api.js";

export default function Directory() {
  const [profiles, setProfiles] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    api.profiles().then(setProfiles).catch((e) => setError(e.message));
  }, []);

  return (
    <>
      <h1>Directory</h1>
      <p className="sub">Everyone&rsquo;s profile. Loaded from the REST service GET /api/profiles.</p>
      {error && <p className="error" role="alert">{error}</p>}
      <div className="cards">
        {profiles.map((p) => (
          <article className="panel" key={p.id}>
            <h3>{[p.firstName, p.lastName].filter(Boolean).join(" ") || p.username}</h3>
            <p className="muted">@{p.username}</p>
            {p.phone && <p>{p.phone}</p>}
            {p.address && <p>{p.address}</p>}
            {p.bio && <p>{p.bio}</p>}
          </article>
        ))}
      </div>
    </>
  );
}
