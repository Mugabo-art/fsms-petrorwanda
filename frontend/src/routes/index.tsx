import { createFileRoute, Link } from "@tanstack/react-router";
import { Button } from "@/components/ui/button";
import { useTheme } from "@/components/theme-provider";
import heroStation from "@/assets/hero-station.jpg";
import {
  ArrowRight,
  ArrowUpRight,
  Moon,
  Sun,
  Check,
  Gauge,
  LineChart,
  Network,
  Lock,
  Workflow,
  FileText,
  Quote,
} from "lucide-react";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: "PetroRwanda FSMS — Fuel station operations, unified" },
      {
        name: "description",
        content:
          "PetroRwanda FSMS is the operations platform for fuel station networks across Rwanda. Reconcile stock, sales, and stations in one audited system.",
      },
      { property: "og:title", content: "PetroRwanda FSMS" },
      {
        property: "og:description",
        content:
          "Reconcile stock, sales, and stations across your network. Built for Rwanda's fuel operators.",
      },
    ],
  }),
  component: Landing,
});

function Landing() {
  const { theme, toggle } = useTheme();
  return (
    <div className="min-h-screen bg-background text-foreground">
      {/* Top nav */}
      <header className="sticky top-0 z-40 border-b border-border/60 bg-background/80 backdrop-blur-md">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-6">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="flex h-8 w-8 items-center justify-center rounded-md bg-primary text-primary-foreground">
              <span className="text-[13px] font-bold tracking-tight">P</span>
            </div>
            <div className="leading-tight">
              <p className="text-sm font-semibold tracking-tight">PetroRwanda</p>
              <p className="-mt-0.5 text-[10px] font-medium uppercase tracking-[0.18em] text-muted-foreground">
                FSMS
              </p>
            </div>
          </Link>
          <nav className="hidden items-center gap-8 md:flex">
            <a href="#platform" className="text-sm text-muted-foreground transition hover:text-foreground">Platform</a>
            <a href="#modules" className="text-sm text-muted-foreground transition hover:text-foreground">Modules</a>
            <a href="#proof" className="text-sm text-muted-foreground transition hover:text-foreground">Customers</a>
            <a href="#security" className="text-sm text-muted-foreground transition hover:text-foreground">Security</a>
          </nav>
          <div className="flex items-center gap-2">
            <Button variant="ghost" size="icon" onClick={toggle} aria-label="Toggle theme" className="h-9 w-9">
              {theme === "dark" ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            </Button>
            <Button asChild variant="ghost" size="sm" className="hidden md:inline-flex">
              <Link to="/dashboard">Sign in</Link>
            </Button>
            <Button asChild size="sm" className="bg-primary text-primary-foreground hover:bg-primary/90">
              <Link to="/dashboard">
                Open console <ArrowRight className="ml-1.5 h-3.5 w-3.5" />
              </Link>
            </Button>
          </div>
        </div>
      </header>

      {/* Hero — full-bleed image with overlay */}
      <section className="relative isolate overflow-hidden">
        <div className="absolute inset-0 -z-10">
          <img
            src={heroStation}
            alt="Fuel station at twilight"
            width={1600}
            height={1024}
            className="h-full w-full object-cover"
          />
          <div className="absolute inset-0 bg-[oklch(0.16_0.04_265)]/85" />
          <div className="absolute inset-0 bg-gradient-to-r from-[oklch(0.16_0.04_265)] via-[oklch(0.16_0.04_265)]/70 to-transparent" />
          <div className="absolute inset-x-0 bottom-0 h-40 bg-gradient-to-b from-transparent to-background" />
        </div>

        <div className="mx-auto grid max-w-7xl grid-cols-1 gap-14 px-6 pb-28 pt-24 md:pt-32 lg:grid-cols-12 lg:pb-36">
          <div className="lg:col-span-7">
            <p className="inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/5 px-3 py-1 text-[11px] font-medium uppercase tracking-[0.16em] text-white/80 backdrop-blur">
              <span className="h-1.5 w-1.5 rounded-full bg-[oklch(0.78_0.21_50)]" />
              Operations platform · Rwanda
            </p>
            <h1 className="mt-7 max-w-[18ch] text-[44px] font-semibold leading-[1.04] tracking-tight text-white md:text-6xl lg:text-[68px]">
              Run every pump, tank and till from one console.
            </h1>
            <p className="mt-6 max-w-xl text-[15px] leading-relaxed text-white/70 md:text-base">
              PetroRwanda FSMS reconciles fuel stock, sales and station performance in real time —
              replacing spreadsheets, paper logs and end-of-month surprises with a single audited
              system of record.
            </p>
            <div className="mt-9 flex flex-wrap items-center gap-3">
              <Button asChild size="lg" className="h-11 bg-white text-[oklch(0.18_0.06_265)] hover:bg-white/90">
                <Link to="/dashboard">
                  Open the console <ArrowRight className="ml-2 h-4 w-4" />
                </Link>
              </Button>
              <Button
                asChild
                size="lg"
                variant="ghost"
                className="h-11 border border-white/20 text-white hover:bg-white/10 hover:text-white"
              >
                <a href="#platform">Book a walkthrough</a>
              </Button>
            </div>
            <div className="mt-10 flex flex-wrap items-center gap-x-6 gap-y-2 text-xs text-white/60">
              {["SOC 2-aligned controls", "Local Kigali support", "Deploys in under a week"].map((t) => (
                <span key={t} className="inline-flex items-center gap-1.5">
                  <Check className="h-3.5 w-3.5 text-[oklch(0.78_0.21_50)]" /> {t}
                </span>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* Logos strip */}
      <section className="border-y border-border/60 bg-card/30">
        <div className="mx-auto max-w-7xl px-6 py-8">
          <div className="flex flex-col items-center gap-6 md:flex-row md:justify-between">
            <p className="text-xs font-medium uppercase tracking-[0.18em] text-muted-foreground">
              Operating across Rwanda's fuel network
            </p>
            <div className="flex flex-wrap items-center justify-center gap-x-10 gap-y-3 opacity-70">
              {["KIVU OIL", "MERIDIAN", "RWAFUEL", "AKAGERA ENERGY", "NYAMATA CO."].map((name) => (
                <span
                  key={name}
                  className="text-sm font-semibold tracking-[0.14em] text-muted-foreground"
                >
                  {name}
                </span>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* Product preview */}
      <section id="platform" className="mx-auto max-w-7xl px-6 py-24 md:py-32">
        <div className="mx-auto max-w-3xl text-center">
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-muted-foreground">
            The console
          </p>
          <h2 className="mt-3 text-3xl font-semibold tracking-tight md:text-5xl">
            Every metric that matters, in one screen.
          </h2>
          <p className="mt-5 text-base leading-relaxed text-muted-foreground">
            Stop stitching together pump tickets, manager WhatsApps and accounting exports.
            The console gives you live tank levels, sales by shift, and station-level P&L the
            moment it happens.
          </p>
        </div>

        {/* Product mock */}
        <div className="relative mx-auto mt-16 max-w-6xl">
          <div className="rounded-2xl border border-border bg-card p-2 shadow-2xl">
            <div className="overflow-hidden rounded-xl border border-border bg-background">
              {/* Window chrome */}
              <div className="flex items-center justify-between border-b border-border bg-card/60 px-4 py-2.5">
                <div className="flex items-center gap-1.5">
                  <span className="h-2.5 w-2.5 rounded-full bg-muted" />
                  <span className="h-2.5 w-2.5 rounded-full bg-muted" />
                  <span className="h-2.5 w-2.5 rounded-full bg-muted" />
                </div>
                <p className="text-[11px] font-medium text-muted-foreground">
                  console.petrorwanda.rw / overview
                </p>
                <div className="w-12" />
              </div>
              {/* Body */}
              <div className="grid grid-cols-1 gap-4 p-5 md:grid-cols-12">
                {/* Sidebar */}
                <div className="col-span-2 hidden flex-col gap-1 md:flex">
                  {[
                    { label: "Overview", active: true },
                    { label: "Stock" },
                    { label: "Sales" },
                    { label: "Stations" },
                    { label: "Reports" },
                  ].map((i) => (
                    <div
                      key={i.label}
                      className={`rounded-md px-2.5 py-1.5 text-xs ${
                        i.active
                          ? "bg-primary/10 font-medium text-primary"
                          : "text-muted-foreground"
                      }`}
                    >
                      {i.label}
                    </div>
                  ))}
                </div>
                {/* Main */}
                <div className="col-span-12 md:col-span-10">
                  <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
                    {[
                      { label: "Litres in stock", value: "284,120", delta: "+2.1%" },
                      { label: "Sales today", value: "RWF 8.14M", delta: "+12.4%" },
                      { label: "Stations live", value: "24 / 26", delta: "92%" },
                      { label: "Reconciled", value: "99.8%", delta: "↑" },
                    ].map((k) => (
                      <div
                        key={k.label}
                        className="rounded-lg border border-border bg-card/60 p-3"
                      >
                        <p className="text-[10px] uppercase tracking-wider text-muted-foreground">
                          {k.label}
                        </p>
                        <p className="mt-1.5 text-lg font-semibold tracking-tight">{k.value}</p>
                        <p className="mt-0.5 text-[10px] font-medium text-success">{k.delta}</p>
                      </div>
                    ))}
                  </div>
                  {/* Chart */}
                  <div className="mt-4 rounded-lg border border-border bg-card/40 p-4">
                    <div className="mb-3 flex items-center justify-between">
                      <p className="text-xs font-medium">Sales · last 14 days</p>
                      <p className="text-[10px] text-muted-foreground">RWF, millions</p>
                    </div>
                    <div className="flex h-32 items-end gap-1.5">
                      {[42, 51, 38, 60, 55, 72, 48, 64, 70, 58, 82, 76, 90, 84].map((h, i) => (
                        <div
                          key={i}
                          className="flex-1 rounded-sm bg-primary/70"
                          style={{ height: `${h}%` }}
                        />
                      ))}
                    </div>
                  </div>
                  {/* Table */}
                  <div className="mt-4 overflow-hidden rounded-lg border border-border">
                    <div className="grid grid-cols-12 border-b border-border bg-card/60 px-3 py-2 text-[10px] font-semibold uppercase tracking-wider text-muted-foreground">
                      <span className="col-span-5">Station</span>
                      <span className="col-span-3">Litres</span>
                      <span className="col-span-2">Sales</span>
                      <span className="col-span-2 text-right">Status</span>
                    </div>
                    {[
                      { s: "Kigali Central", l: "42,180", v: "RWF 1.2M", k: "ok" },
                      { s: "Nyamirambo", l: "12,400", v: "RWF 480K", k: "warn" },
                      { s: "Musanze Hwy", l: "31,720", v: "RWF 910K", k: "ok" },
                      { s: "Rubavu Lake", l: "8,140", v: "RWF 220K", k: "low" },
                    ].map((r) => (
                      <div
                        key={r.s}
                        className="grid grid-cols-12 border-b border-border/60 px-3 py-2 text-xs last:border-0"
                      >
                        <span className="col-span-5 font-medium">{r.s}</span>
                        <span className="col-span-3 text-muted-foreground">{r.l}</span>
                        <span className="col-span-2 text-muted-foreground">{r.v}</span>
                        <span className="col-span-2 text-right">
                          <span
                            className={`inline-block h-1.5 w-1.5 rounded-full ${
                              r.k === "ok"
                                ? "bg-success"
                                : r.k === "warn"
                                  ? "bg-warning"
                                  : "bg-destructive"
                            }`}
                          />
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Modules grid */}
      <section id="modules" className="border-t border-border/60 bg-card/20">
        <div className="mx-auto max-w-7xl px-6 py-24 md:py-32">
          <div className="grid grid-cols-1 gap-12 lg:grid-cols-12">
            <div className="lg:col-span-4">
              <p className="text-xs font-semibold uppercase tracking-[0.18em] text-muted-foreground">
                Modules
              </p>
              <h2 className="mt-3 text-3xl font-semibold tracking-tight md:text-4xl">
                Built around how fuel stations actually run.
              </h2>
              <p className="mt-5 text-sm leading-relaxed text-muted-foreground">
                Every module is wired into the same ledger, so a tank dip in Musanze updates
                stock, sales reconciliation and reports in one transaction.
              </p>
              <div className="mt-8 flex items-center gap-2 text-sm font-medium text-primary">
                <Link to="/dashboard" className="inline-flex items-center gap-1.5 hover:underline">
                  Tour the console <ArrowUpRight className="h-4 w-4" />
                </Link>
              </div>
            </div>
            <div className="lg:col-span-8">
              <div className="grid grid-cols-1 divide-y divide-border border-y border-border md:grid-cols-2 md:divide-x md:divide-y-0">
                {[
                  {
                    icon: Gauge,
                    title: "Fuel Stock",
                    desc: "Tank-level inventory with delivery logs, dip reconciliation and low-stock alerts before the pump runs dry.",
                    href: "/fuel-stock",
                  },
                  {
                    icon: LineChart,
                    title: "Sales & Transactions",
                    desc: "Filter every litre sold by station, shift or attendant. Daily summaries that match the till to the cent.",
                    href: "/sales",
                  },
                  {
                    icon: Network,
                    title: "Station Management",
                    desc: "Onboard stations, assign managers, track operational status across Kigali and the provinces.",
                    href: "/stations",
                  },
                  {
                    icon: FileText,
                    title: "Reports",
                    desc: "Audit-ready PDF and CSV exports for tax, regulator and supplier reporting in one click.",
                    href: "/reports",
                  },
                ].map((m) => (
                  <Link
                    key={m.title}
                    to={m.href}
                    className="group flex flex-col gap-3 p-7 transition hover:bg-card/60"
                  >
                    <m.icon className="h-5 w-5 text-primary" strokeWidth={1.75} />
                    <div className="flex items-center gap-1.5">
                      <h3 className="text-base font-semibold">{m.title}</h3>
                      <ArrowUpRight className="h-3.5 w-3.5 text-muted-foreground transition group-hover:translate-x-0.5 group-hover:-translate-y-0.5 group-hover:text-foreground" />
                    </div>
                    <p className="text-sm leading-relaxed text-muted-foreground">{m.desc}</p>
                  </Link>
                ))}
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Proof / Stats */}
      <section id="proof" className="mx-auto max-w-7xl px-6 py-24 md:py-32">
        <div className="grid grid-cols-1 gap-12 lg:grid-cols-12 lg:items-end">
          <div className="lg:col-span-5">
            <p className="text-xs font-semibold uppercase tracking-[0.18em] text-muted-foreground">
              In production
            </p>
            <h2 className="mt-3 text-3xl font-semibold tracking-tight md:text-4xl">
              Numbers from operators using FSMS today.
            </h2>
          </div>
          <div className="grid grid-cols-2 gap-x-8 gap-y-10 lg:col-span-7 lg:grid-cols-3">
            {[
              { value: "26", label: "Stations on platform" },
              { value: "4.2M L", label: "Reconciled monthly" },
              { value: "RWF 184M", label: "Revenue tracked / mo" },
              { value: "−68%", label: "End-of-month variance" },
              { value: "12 min", label: "Avg. shift close-out" },
              { value: "99.9%", label: "Sync uptime" },
            ].map((s) => (
              <div key={s.label} className="border-l border-border pl-4">
                <p className="text-3xl font-semibold tracking-tight md:text-4xl">{s.value}</p>
                <p className="mt-2 text-xs uppercase tracking-wider text-muted-foreground">
                  {s.label}
                </p>
              </div>
            ))}
          </div>
        </div>

        {/* Testimonial */}
        <figure className="mt-20 grid grid-cols-1 gap-8 rounded-2xl border border-border bg-card p-8 md:p-12 lg:grid-cols-12">
          <Quote className="h-7 w-7 text-primary lg:col-span-1" strokeWidth={1.5} />
          <div className="lg:col-span-11">
            <blockquote className="text-xl font-medium leading-snug tracking-tight md:text-2xl">
              “We closed our first month on FSMS with a reconciliation variance under one
              percent. Before, that took our accountants four days. Now it's a Monday
              morning report.”
            </blockquote>
            <figcaption className="mt-6 flex items-center gap-3 text-sm">
              <div className="flex h-9 w-9 items-center justify-center rounded-full bg-primary/10 text-primary font-semibold">
                JM
              </div>
              <div>
                <p className="font-medium">Jean-Marie U.</p>
                <p className="text-muted-foreground">Operations Director, Kivu Oil · 8 stations</p>
              </div>
            </figcaption>
          </div>
        </figure>
      </section>

      {/* Security band */}
      <section id="security" className="border-t border-border/60 bg-card/20">
        <div className="mx-auto grid max-w-7xl grid-cols-1 gap-12 px-6 py-20 lg:grid-cols-12">
          <div className="lg:col-span-5">
            <p className="text-xs font-semibold uppercase tracking-[0.18em] text-muted-foreground">
              Security & control
            </p>
            <h2 className="mt-3 text-3xl font-semibold tracking-tight md:text-4xl">
              Built to satisfy auditors, not annoy them.
            </h2>
          </div>
          <div className="grid grid-cols-1 gap-8 sm:grid-cols-3 lg:col-span-7">
            {[
              {
                icon: Lock,
                title: "Role-based access",
                desc: "Granular permissions per role, station and shift.",
              },
              {
                icon: Workflow,
                title: "Immutable ledger",
                desc: "Every transaction signed, timestamped and exportable.",
              },
              {
                icon: FileText,
                title: "Regulator-ready",
                desc: "Pre-built exports for RRA and energy authority filings.",
              },
            ].map((s) => (
              <div key={s.title}>
                <s.icon className="h-5 w-5 text-primary" strokeWidth={1.75} />
                <p className="mt-4 text-sm font-semibold">{s.title}</p>
                <p className="mt-1.5 text-sm leading-relaxed text-muted-foreground">{s.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="mx-auto max-w-7xl px-6 py-24 md:py-32">
        <div className="rounded-2xl border border-border bg-[oklch(0.18_0.06_265)] p-10 md:p-16">
          <div className="grid grid-cols-1 items-end gap-10 lg:grid-cols-12">
            <div className="lg:col-span-8">
              <h2 className="text-3xl font-semibold tracking-tight text-white md:text-5xl">
                Bring your network online this quarter.
              </h2>
              <p className="mt-5 max-w-xl text-base leading-relaxed text-white/70">
                Most operators are live within five working days. We migrate your stock,
                stations and historical sales for you.
              </p>
            </div>
            <div className="flex flex-wrap items-center gap-3 lg:col-span-4 lg:justify-end">
              <Button asChild size="lg" className="h-11 bg-white text-[oklch(0.18_0.06_265)] hover:bg-white/90">
                <Link to="/dashboard">
                  Open the console <ArrowRight className="ml-2 h-4 w-4" />
                </Link>
              </Button>
              <Button
                asChild
                size="lg"
                variant="ghost"
                className="h-11 border border-white/20 text-white hover:bg-white/10 hover:text-white"
              >
                <a href="mailto:hello@petrorwanda.rw">Talk to sales</a>
              </Button>
            </div>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t border-border/60">
        <div className="mx-auto grid max-w-7xl grid-cols-2 gap-10 px-6 py-14 md:grid-cols-5">
          <div className="col-span-2">
            <div className="flex items-center gap-2.5">
              <div className="flex h-8 w-8 items-center justify-center rounded-md bg-primary text-primary-foreground">
                <span className="text-[13px] font-bold tracking-tight">P</span>
              </div>
              <p className="text-sm font-semibold tracking-tight">PetroRwanda FSMS</p>
            </div>
            <p className="mt-4 max-w-xs text-sm text-muted-foreground">
              The operations platform for fuel station networks across Rwanda.
            </p>
          </div>
          {[
            { title: "Product", links: [["Dashboard", "/dashboard"], ["Fuel Stock", "/fuel-stock"], ["Sales", "/sales"], ["Stations", "/stations"], ["Reports", "/reports"]] },
            { title: "Company", links: [["About", "#"], ["Customers", "#proof"], ["Security", "#security"], ["Contact", "#"]] },
            { title: "Legal", links: [["Privacy", "#"], ["Terms", "#"], ["DPA", "#"]] },
          ].map((col) => (
            <div key={col.title}>
              <p className="text-xs font-semibold uppercase tracking-[0.16em] text-muted-foreground">
                {col.title}
              </p>
              <ul className="mt-4 space-y-2.5">
                {col.links.map(([label, href]) => (
                  <li key={label}>
                    {href.startsWith("/") ? (
                      <Link to={href} className="text-sm text-foreground/80 hover:text-foreground">
                        {label}
                      </Link>
                    ) : (
                      <a href={href} className="text-sm text-foreground/80 hover:text-foreground">
                        {label}
                      </a>
                    )}
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </div>
        <div className="border-t border-border/60">
          <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-3 px-6 py-6 text-xs text-muted-foreground md:flex-row">
            <p>© 2026 PetroRwanda FSMS · Kigali, Rwanda</p>
            <p>Built for Rwanda's energy network.</p>
          </div>
        </div>
      </footer>
    </div>
  );
}
