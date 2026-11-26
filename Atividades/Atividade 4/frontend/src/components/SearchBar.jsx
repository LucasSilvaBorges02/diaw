import '../css/SearchBar.css'

function SearchBar({ valor, onChange }) {
  return (
    <div className="search-bar">
      <span className="search-bar__icone" aria-hidden="true">🔎</span>
      <input
        type="search"
        placeholder="Pesquisar Pokémon por nome ou número..."
        value={valor}
        onChange={(e) => onChange(e.target.value)}
        aria-label="Pesquisar Pokémon"
      />
      {valor && (
        <button className="search-bar__limpar" onClick={() => onChange('')} aria-label="Limpar pesquisa">
          ✕
        </button>
      )}
    </div>
  )
}

export default SearchBar
