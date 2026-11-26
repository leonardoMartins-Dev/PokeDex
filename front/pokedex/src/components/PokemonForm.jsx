import { useState } from 'react'
import { Modal, MultiSelect, NumberInput, TextInput } from '@mantine/core'
import { STAT_LABELS, typeInfo } from '../utils/pokemon'
import './PokemonForm.css'

const EMPTY_STATS = Object.fromEntries(Object.keys(STAT_LABELS).map((key) => [key, '']))

const inputClassNames = { input: 'form-input', label: 'form-label', error: 'form-error' }

// Conteúdo do formulário. Recebe key diferente a cada abertura, então o estado sempre começa limpo
function PokemonFormContent({ pokemon, types, onCancel, onSubmit }) {
  const isEdit = pokemon !== null
  const [id, setId] = useState(isEdit ? pokemon.id : '')
  const [name, setName] = useState(isEdit ? pokemon.name : '')
  const [stats, setStats] = useState(isEdit ? pokemon.stats : EMPTY_STATS)
  const [typeIds, setTypeIds] = useState(isEdit ? pokemon.types.map((type) => String(type.id)) : [])
  const [errors, setErrors] = useState({})
  const [apiError, setApiError] = useState(null)
  const [saving, setSaving] = useState(false)

  const typeOptions = types.map((type) => ({ value: String(type.id), label: typeInfo(type.name).label }))

  function validate() {
    const found = {}
    if (!name.trim()) found.name = 'Informe o nome'
    if (!isEdit && id !== '' && !(Number.isInteger(id) && id > 0)) found.id = 'Use um número inteiro positivo'
    for (const key of Object.keys(STAT_LABELS)) {
      const value = stats[key]
      if (!Number.isInteger(value) || value < 1 || value > 255) found[`stats.${key}`] = 'De 1 a 255'
    }
    return found
  }

  async function handleSubmit(event) {
    event.preventDefault()
    const found = validate()
    setErrors(found)
    setApiError(null)
    if (Object.keys(found).length > 0) return

    const payload = {
      ...(!isEdit && id !== '' ? { id } : {}),
      name: name.trim(),
      stats,
      types: typeIds.map((typeId) => ({ id: Number(typeId) })),
    }

    setSaving(true)
    try {
      await onSubmit(payload)
    } catch (error) {
      // Erros devolvidos pela API (ID repetido, campo inválido...) aparecem no formulário
      setApiError(error.message)
      setErrors(error.fields ?? {})
      setSaving(false)
    }
  }

  return (
    <form className="pokemon-form" onSubmit={handleSubmit} noValidate>
      <div className="form-row">
        <NumberInput
          classNames={inputClassNames}
          label="Nº"
          placeholder="Automático"
          description={isEdit ? undefined : 'Deixe vazio para usar o próximo'}
          value={id}
          onChange={setId}
          disabled={isEdit}
          min={1}
          allowDecimal={false}
          allowNegative={false}
          hideControls
          error={errors.id}
        />
        <TextInput
          classNames={inputClassNames}
          label="Nome"
          placeholder="Ex.: Chikorita"
          value={name}
          onChange={(event) => setName(event.currentTarget.value)}
          maxLength={30}
          required
          error={errors.name}
          data-autofocus
        />
      </div>

      <MultiSelect
        classNames={{ ...inputClassNames, pill: 'form-pill', dropdown: 'form-dropdown', option: 'form-option' }}
        label="Tipos"
        placeholder={typeIds.length < 2 ? 'Escolha até 2 tipos' : undefined}
        data={typeOptions}
        value={typeIds}
        onChange={setTypeIds}
        maxValues={2}
        clearable
        comboboxProps={{ withinPortal: true, zIndex: 1000 }}
        error={errors.types}
      />

      <fieldset className="form-stats">
        <legend>Atributos (1 a 255)</legend>
        {Object.entries(STAT_LABELS).map(([key, label]) => (
          <NumberInput
            key={key}
            classNames={inputClassNames}
            label={label}
            value={stats[key]}
            onChange={(value) => setStats((current) => ({ ...current, [key]: value }))}
            min={1}
            max={255}
            allowDecimal={false}
            allowNegative={false}
            clampBehavior="strict"
            required
            error={errors[`stats.${key}`]}
          />
        ))}
      </fieldset>

      {apiError && (
        <p className="form-api-error" role="alert">
          {apiError}
        </p>
      )}

      <div className="form-actions">
        <button type="button" className="filter-button" onClick={onCancel} disabled={saving}>
          Cancelar
        </button>
        <button type="submit" className="filter-button active" disabled={saving}>
          {saving ? 'Salvando...' : isEdit ? 'Salvar alterações' : 'Cadastrar'}
        </button>
      </div>
    </form>
  )
}

// Modal de cadastro (pokemon = null) e edição (pokemon = o Pokémon a editar)
function PokemonForm({ opened, pokemon, types, onClose, onSubmit }) {
  return (
    <Modal
      opened={opened}
      onClose={onClose}
      title={pokemon ? `Editar ${pokemon.name}` : 'Novo Pokémon'}
      centered
      size="lg"
      classNames={{ content: 'form-modal', header: 'form-modal-header', title: 'form-modal-title', close: 'form-modal-close' }}
      overlayProps={{ backgroundOpacity: 0.7, blur: 4 }}
    >
      {opened && (
        <PokemonFormContent
          key={pokemon?.id ?? 'new'}
          pokemon={pokemon}
          types={types}
          onCancel={onClose}
          onSubmit={onSubmit}
        />
      )}
    </Modal>
  )
}

export default PokemonForm
