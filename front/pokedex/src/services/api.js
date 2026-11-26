// Comunicação com o backend Spring Boot (que guarda os dados no MongoDB).
// O endereço pode ser trocado criando um .env com VITE_API_URL=http://outro-endereco/api
const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'

// Faz a requisição e devolve o JSON; em caso de erro, lança um Error com a mensagem da API
async function request(path, options = {}) {
  let response
  try {
    response = await fetch(`${API_URL}${path}`, {
      ...options,
      headers: options.body ? { 'Content-Type': 'application/json' } : undefined,
    })
  } catch {
    throw new Error('Não foi possível conectar à API. Verifique se o backend está rodando.')
  }

  if (response.status === 204) return null

  const body = await response.json().catch(() => null)
  if (!response.ok) {
    const error = new Error(body?.message ?? `A API respondeu com erro ${response.status}`)
    error.status = response.status
    error.fields = body?.fields ?? {}
    throw error
  }
  return body
}

// Tudo de uma vez, no mesmo formato do antigo pokedex-data.json: { types, pokemon, trainers }
export function getPokedex() {
  return request('/pokedex')
}

export function getPokemon(id) {
  return request(`/pokemons/${id}`)
}

export function createPokemon(pokemon) {
  return request('/pokemons', { method: 'POST', body: JSON.stringify(pokemon) })
}

export function updatePokemon(id, pokemon) {
  return request(`/pokemons/${id}`, { method: 'PUT', body: JSON.stringify(pokemon) })
}

export function deletePokemon(id) {
  return request(`/pokemons/${id}`, { method: 'DELETE' })
}
