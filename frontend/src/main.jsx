import React, { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import './style.css'

const api = '/urls'

async function request(path = '', method = 'GET', url) {
  let response
  try {
    response = await fetch(api + path, {
      method,
      ...(url === undefined ? {} : {
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ url }),
      }),
    })
  } catch {
    throw new Error('Could not reach the API. Check that Spring Boot is running.')
  }
  if (!response.ok) {
    throw new Error(response.status >= 500
      ? `The API returned ${response.status}. Check the Spring Boot logs.`
      : `The API returned ${response.status}. Check the request and try again.`)
  }
  return response.status === 204 ? null : response.json()
}

function destination(value) {
  try {
    const url = new URL(value)
    if (url.protocol === 'https:' || url.protocol === 'http:') return url.href
  } catch {
    // Existing data may contain a value the create form would reject.
  }
  return null
}

function App() {
  const [links, setLinks] = useState([])
  const [value, setValue] = useState('')
  const [editing, setEditing] = useState(null)
  const [busy, setBusy] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [loaded, setLoaded] = useState(false)

  async function run(action) {
    setBusy(true)
    setError('')
    setNotice('')
    try {
      await action()
    } catch (failure) {
      setError(failure.message)
    } finally {
      setBusy(false)
    }
  }

  function load() {
    return run(async () => {
      const items = await request()
      setLinks([...items].sort((a, b) => b.id - a.id))
      setLoaded(true)
    })
  }

  useEffect(() => { load() }, [])

  function cancel() {
    setEditing(null)
    setValue('')
  }

  function save(event) {
    event.preventDefault()
    const url = value.trim()
    if (!destination(url)) {
      setError('Enter a complete http:// or https:// URL.')
      return
    }
    return run(async () => {
      const saved = editing
        ? await request('/' + encodeURIComponent(editing.shortUrl), 'PUT', url)
        : await request('', 'POST', url)
      setLinks(items => editing
        ? items.map(item => item.id === saved.id ? saved : item)
        : [saved, ...items])
      cancel()
      setNotice(editing ? 'Destination updated.' : 'Short link created.')
    })
  }

  function remove(link) {
    if (!window.confirm(`Delete the mapping for ${link.shortUrl || link.url}?`)) return
    return run(async () => {
      await request('/' + link.id, 'DELETE')
      setLinks(items => items.filter(item => item.id !== link.id))
      if (editing?.id === link.id) cancel()
      setNotice('Link deleted.')
    })
  }

  function copy(link) {
    return run(async () => {
      const shareUrl = new URL('/', window.location.origin)
      shareUrl.searchParams.set('code', link.shortUrl)
      try {
        await navigator.clipboard.writeText(shareUrl.href)
        setNotice('Short link copied.')
      } catch {
        setError('Could not access the clipboard. Open the short link to copy its address.')
      }
    })
  }

  return (
    <>
      <header><div className="shell brand"><span className="mark" aria-hidden="true">↝</span> Shortlink</div></header>
      <main className="shell">
        <section className="hero">
          <h1>Shorten a link.</h1>
          <p>Create a short address you can share and update later.</p>
        </section>
        <form className="card composer" onSubmit={save}>
          <label htmlFor="destination">{editing ? `New destination for ${editing.shortUrl}` : 'Destination URL'}</label>
          <div className="form-row">
            <input id="destination" type="url" placeholder="https://example.com/your-long-link"
              required value={value} onChange={event => setValue(event.target.value)} />
            <button className="primary" disabled={busy}>{editing ? 'Save destination' : 'Shorten link'}</button>
            {editing && <button type="button" onClick={cancel} disabled={busy}>Cancel</button>}
          </div>
        </form>
        {error && <p className="feedback error" role="alert">{error}</p>}
        {notice && <p className="feedback" role="status">{notice}</p>}
        <section className="library" aria-labelledby="links-heading">
          <div className="section-head">
            <h2 id="links-heading">Your links {loaded && <span>{links.length}</span>}</h2>
            <button type="button" onClick={load} disabled={busy}>Refresh</button>
          </div>
          <div className="card">
            {links.length === 0 && <p className="empty">
              {busy ? 'Loading links…' : loaded ? 'No links yet. Add a destination above to get started.' : 'Could not load links.'}
            </p>}
            {links.length > 0 && <ul className="link-list">
              {links.map(link => (
                <li key={link.id}>
                  <div className="link-info">
                    {link.shortUrl
                      ? <a className="code" href={`/?code=${encodeURIComponent(link.shortUrl)}`} target="_blank" rel="noreferrer">{link.shortUrl}</a>
                      : <strong>Missing short code</strong>}
                    <span className="long-url" title={link.url}>{link.url}</span>
                  </div>
                  <div className="actions">
                    {link.shortUrl && <>
                      <button type="button" disabled={busy} onClick={() => copy(link)}>Copy</button>
                      <button type="button" disabled={busy} onClick={() => {
                        setEditing(link)
                        setValue(link.url)
                        document.getElementById('destination').focus()
                      }}>Edit</button>
                    </>}
                    <button className="danger" type="button" disabled={busy} onClick={() => remove(link)}>Delete</button>
                  </div>
                </li>
              ))}
            </ul>}
          </div>
        </section>
      </main>
    </>
  )
}

function FollowLink({ code }) {
  const [error, setError] = useState('')

  useEffect(() => {
    request('/' + encodeURIComponent(code)).then(link => {
      const url = destination(link.url)
      if (!url) throw new Error('This link has an invalid destination.')
      window.location.replace(url)
    }).catch(failure => setError(failure.message))
  }, [code])

  return <main className="shell follow"><h1>{error ? 'Could not open link' : 'Opening link…'}</h1>
    {error && <p role="alert">{error}</p>}
    <a href="/">Back to Shortlink</a>
  </main>
}

const code = new URLSearchParams(window.location.search).get('code')
createRoot(document.getElementById('root')).render(code ? <FollowLink code={code} /> : <App />)
