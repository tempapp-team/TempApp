import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useEffect, useState } from 'react'
import {
    createTelegramLink,
    getTelegramAccount,
    unlinkTelegram,
    type TelegramLink,
} from '../api/telegram'
import { useUse24h } from '../hooks/useUse24h'
import { formatDateTime } from '../utils/dates'
import { getErrorMessage } from '../utils/errors'

function formatRemaining(ms: number): string {
  const total = Math.max(0, Math.floor(ms / 1000))
  const m = Math.floor(total / 60)
  const s = total % 60
  return `${m}:${String(s).padStart(2, '0')}`
}

export default function TelegramPage() {
  const queryClient = useQueryClient()
  const use24h = useUse24h()
  const [link, setLink] = useState<TelegramLink | null>(null)
  const [now, setNow] = useState(() => Date.now())
  const [copied, setCopied] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const accountQ = useQuery({
    queryKey: ['telegram-account'],
    queryFn: getTelegramAccount,
    refetchInterval: (query) => (link && !query.state.data?.linked ? 3000 : false),
  })

  useEffect(() => {
    if (!link) return
    const id = window.setInterval(() => setNow(Date.now()), 1000)
    return () => window.clearInterval(id)
  }, [link])

  const createLink = useMutation({
    mutationFn: createTelegramLink,
    onSuccess: (data) => {
      setLink(data)
      setNow(Date.now())
      setCopied(false)
    },
  })

  const unlink = useMutation({
    mutationFn: unlinkTelegram,
    onSuccess: () => {
      setLink(null)
      return queryClient.invalidateQueries({ queryKey: ['telegram-account'] })
    },
  })

  const account = accountQ.data
  const remaining = link ? new Date(link.expiresAt).getTime() - now : 0
  const linkActive = Boolean(link) && !account?.linked && remaining > 0
  const linkExpired = Boolean(link) && !account?.linked && remaining <= 0

  const onCreate = async () => {
    setError(null)
    try {
      await createLink.mutateAsync()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  const onUnlink = async () => {
    if (!window.confirm('Отвязать Telegram? Уведомления в Telegram перестанут приходить.')) return
    setError(null)
    try {
      await unlink.mutateAsync()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  const onCopy = async () => {
    if (!link) return
    await navigator.clipboard.writeText(link.link)
    setCopied(true)
  }

  return (
    <div className="page">
      <div className="page-header">
        <h1>Telegram</h1>
      </div>

      {accountQ.isError && <p className="form-error">{getErrorMessage(accountQ.error)}</p>}
      {error && <p className="form-error">{error}</p>}
      {accountQ.isLoading && <p className="muted">Загрузка…</p>}

      {account?.linked && (
        <section className="panel telegram-status">
          <h2>Telegram привязан</h2>
          <p>
            Аккаунт: <strong>{account.username ? `@${account.username}` : 'без username'}</strong>
          </p>
          {account.linkedAt && (
            <p className="muted">Привязан: {formatDateTime(account.linkedAt, use24h)}</p>
          )}
          <button type="button" className="btn btn-danger" onClick={onUnlink} disabled={unlink.isPending}>
            {unlink.isPending ? 'Отвязываем…' : 'Отвязать'}
          </button>
        </section>
      )}

      {account && !account.linked && (
        <section className="panel telegram-status">
          <h2>Telegram не привязан</h2>
          <p className="muted">
            Привяжите Telegram, чтобы получать уведомления и управлять задачами через бота.
          </p>

          {linkActive && link && (
            <div className="telegram-link">
              <p>
                Откройте ссылку и нажмите «Start» в Telegram. Ссылка действует ещё{' '}
                <strong>{formatRemaining(remaining)}</strong>.
              </p>
              <div className="telegram-link-actions">
                <a href={link.link} target="_blank" rel="noreferrer" className="btn">
                  Открыть Telegram
                </a>
                <button type="button" className="btn btn-secondary" onClick={onCopy}>
                  {copied ? 'Скопировано' : 'Копировать ссылку'}
                </button>
              </div>
              <code className="telegram-link-text">{link.link}</code>
              <p className="muted">Ожидаем подтверждения от бота…</p>
            </div>
          )}

          {linkExpired && <p className="form-error">Срок действия ссылки истёк. Создайте новую.</p>}

          {!linkActive && (
            <button type="button" className="btn" onClick={onCreate} disabled={createLink.isPending}>
              {createLink.isPending ? 'Создаём…' : linkExpired ? 'Создать новую ссылку' : 'Привязать Telegram'}
            </button>
          )}
        </section>
      )}
    </div>
  )
}