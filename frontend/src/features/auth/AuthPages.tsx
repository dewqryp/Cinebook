import { zodResolver } from '@hookform/resolvers/zod'
import { ArrowLeft, ArrowRight, Eye, EyeOff, Film } from 'lucide-react'
import { useState, type InputHTMLAttributes, type ReactNode } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { z } from 'zod'
import { useAuth } from './useAuth'
import { authApi } from '@/shared/api/services'
import { toApiError } from '@/shared/api/client'
import { Button } from '@/shared/ui/button'
import { Input } from '@/shared/ui/input'

const signInSchema = z.object({
  email: z.string().email('Enter a valid email address.'),
  password: z.string().min(8, 'Password must be at least 8 characters.'),
})

const signUpSchema = z
  .object({
    email: z.string().email('Enter a valid email address.'),
    firstName: z.string().trim().min(1, 'Enter your first name.'),
    secondName: z.string().trim().min(1, 'Enter your last name.'),
    password: z
      .string()
      .min(8, 'Use at least 8 characters.')
      .max(100, 'Password must be 100 characters or fewer.'),
    confirmPassword: z.string(),
  })
  .refine((value) => value.password === value.confirmPassword, {
    message: 'Passwords do not match.',
    path: ['confirmPassword'],
  })

type SignInValues = z.infer<typeof signInSchema>
type SignUpValues = z.infer<typeof signUpSchema>

function AuthScaffold({
  title,
  subtitle,
  children,
  footer,
}: {
  title: string
  subtitle: string
  children: ReactNode
  footer: ReactNode
}) {
  return (
    <section className="auth-page">
      <Link to="/" className="auth-back"><ArrowLeft size={16} /> Back to CineBook</Link>
      <div className="auth-panel">
        <div className="auth-panel__art" aria-hidden="true">
          <Film size={34} strokeWidth={1.2} />
          <span>THE NEXT<br />FRAME IS YOURS</span>
          <div className="auth-panel__line" />
        </div>
        <div className="auth-panel__form">
          <h1>{title}</h1>
          <p className="auth-panel__subtitle">{subtitle}</p>
          {children}
          <div className="auth-panel__footer">{footer}</div>
        </div>
      </div>
    </section>
  )
}

export function SignInPage() {
  const { signIn } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [apiError, setApiError] = useState('')
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<SignInValues>({ resolver: zodResolver(signInSchema) })
  const destination =
    (location.state as { from?: { pathname?: string } } | null)?.from?.pathname ||
    '/movies'

  const submit = async (values: SignInValues) => {
    setApiError('')
    try {
      await signIn(values.email, values.password)
      navigate(destination, { replace: true })
    } catch (error) {
      setApiError(toApiError(error).message)
    }
  }

  return (
    <AuthScaffold
      title="Welcome back."
      subtitle="Sign in to see the live programme and your bookings."
      footer={<>New to CineBook? <Link to="/register">Create an account <ArrowRight size={14} /></Link></>}
    >
      <form className="form-stack" onSubmit={handleSubmit(submit)} noValidate>
        {apiError && <p className="form-alert" role="alert">{apiError}</p>}
        <label className="field">
          <span>Email address</span>
          <Input type="email" autoComplete="email" placeholder="you@example.com" {...register('email')} />
          {errors.email && <small className="field-error">{errors.email.message}</small>}
        </label>
        <label className="field">
          <span>Password</span>
          <PasswordInput autoComplete="current-password" {...register('password')} />
          {errors.password && <small className="field-error">{errors.password.message}</small>}
        </label>
        <p className="auth-security-note">Your sign-in is verified using CineBook’s HTTP Basic API. Credentials stay in this tab only.</p>
        <Button type="submit" disabled={isSubmitting} className="form-submit">
          {isSubmitting ? 'Signing in…' : 'Sign in'} <ArrowRight size={16} />
        </Button>
      </form>
    </AuthScaffold>
  )
}

export function SignUpPage() {
  const { signIn } = useAuth()
  const navigate = useNavigate()
  const [apiError, setApiError] = useState('')
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<SignUpValues>({ resolver: zodResolver(signUpSchema) })

  const submit = async (values: SignUpValues) => {
    setApiError('')
    let accountCreated = false
    try {
      await authApi.register({
        email: values.email,
        firstName: values.firstName,
        secondName: values.secondName,
        password: values.password,
      })
      accountCreated = true
      await signIn(values.email, values.password)
      navigate('/movies', { replace: true })
    } catch (error) {
      setApiError(
        accountCreated
          ? 'Your account was created, but CineBook could not verify the sign-in. Please sign in with your new credentials.'
          : toApiError(error).message,
      )
    }
  }

  return (
    <AuthScaffold
      title="Make it a movie night."
      subtitle="Create an account to see real screenings and reserve your seats."
      footer={<>Already have an account? <Link to="/sign-in">Sign in <ArrowRight size={14} /></Link></>}
    >
      <form className="form-stack" onSubmit={handleSubmit(submit)} noValidate>
        {apiError && <p className="form-alert" role="alert">{apiError}</p>}
        <div className="form-row">
          <label className="field">
            <span>First name</span>
            <Input autoComplete="given-name" {...register('firstName')} />
            {errors.firstName && <small className="field-error">{errors.firstName.message}</small>}
          </label>
          <label className="field">
            <span>Last name</span>
            <Input autoComplete="family-name" {...register('secondName')} />
            {errors.secondName && <small className="field-error">{errors.secondName.message}</small>}
          </label>
        </div>
        <label className="field">
          <span>Email address</span>
          <Input type="email" autoComplete="email" placeholder="you@example.com" {...register('email')} />
          {errors.email && <small className="field-error">{errors.email.message}</small>}
        </label>
        <label className="field">
          <span>Password</span>
          <PasswordInput autoComplete="new-password" {...register('password')} />
          {errors.password && <small className="field-error">{errors.password.message}</small>}
        </label>
        <label className="field">
          <span>Confirm password</span>
          <PasswordInput autoComplete="new-password" {...register('confirmPassword')} />
          {errors.confirmPassword && <small className="field-error">{errors.confirmPassword.message}</small>}
        </label>
        <p className="auth-security-note">Your credentials are used for HTTP Basic sign-in and are not saved to local storage.</p>
        <Button type="submit" disabled={isSubmitting} className="form-submit">
          {isSubmitting ? 'Creating account…' : 'Create account'} <ArrowRight size={16} />
        </Button>
      </form>
    </AuthScaffold>
  )
}

function PasswordInput({
  autoComplete,
  ...props
}: InputHTMLAttributes<HTMLInputElement>) {
  const [visible, setVisible] = useState(false)
  return (
    <span className="password-input">
      <Input
        type={visible ? 'text' : 'password'}
        autoComplete={autoComplete}
        {...props}
      />
      <button
        className="password-input__toggle"
        type="button"
        onClick={() => setVisible((shown) => !shown)}
        aria-label={visible ? 'Hide password' : 'Show password'}
      >
        {visible ? <EyeOff size={17} /> : <Eye size={17} />}
      </button>
    </span>
  )
}
