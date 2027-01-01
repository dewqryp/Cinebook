# CineBook

CineBook is a responsive React frontend for the CineBook cinema-booking REST API.
It uses React Router, TanStack Query, Axios, Tailwind CSS, React Hook Form, Zod,
Lucide, and Framer Motion. The interface only presents data and actions supported
by the backend; it does not invent movie artwork, cinema locations, currency, or
payment processing.

## Run locally

```sh
npm install
npm run dev
```

The Vite server proxies `/api` requests to `http://localhost:8080` by default.
Set `VITE_BACKEND_PROXY_TARGET` in a local `.env` file to point at another
backend URL. The backend must be running and reachable. Production hosting needs
a same-origin `/api` proxy or backend CORS configuration.

## Checks

```sh
npm test
npm run lint
npm run build
```

## Authentication and product limits

Registration is public. Sign-in verifies HTTP Basic credentials with a
protected API request; credentials are held only in the current tab's memory
and are cleared on sign-out or refresh. There is no JWT, login endpoint, or
current-user endpoint in the backend contract.

Screening availability is refreshed periodically. Booking creation sends the
selected screening and seat IDs to the server, which is authoritative for
availability and price. A conflict refreshes availability and requires a new
selection.

The payment API only creates a `PENDING` record. The frontend does not collect
card information, charge a card, or present that record as a successful payment
or confirmed booking. Amounts have no currency in the API response, and movie
and screening responses do not include posters or cinema locations.
