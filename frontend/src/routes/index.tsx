import { createFileRoute, Link } from "@tanstack/react-router";
import { Button } from "@/components/ui/button";
import { useTheme } from "@/components/theme-provider";
import {
  Flame, Fuel, BarChart3, Building2, ShieldCheck, Zap, ArrowRight,
  Moon, Sun, Sparkles, TrendingUp, Globe2, CheckCircle2,
} from "lucide-react";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: "PetroRwanda FSMS — Modern Fuel Station Management" },
      { name: "description", content: "Real-time fuel inventory, sales and station management built for Rwanda's energy network." },
      { property: "og:title", content: "PetroRwanda FSMS" },
      { property: "og:description", content: "The all-in-one operations platform for fuel stations across Rwanda." },
    ],
  }),
  component: Landing,
});

function Landing() {
  const { theme, toggle } = useTheme();
  return (
    <div className="relative min-h-screen overflow-hidden bg-background">
      {/* Mesh background */}
      <div className="pointer-events-none absolute inset-0 gradient-mesh opacity-80" />
      <div className="pointer-events-none absolute -top-40 left-1/2 h-[520px] w-[520px] -translate-x-1/2 rounded-full bg-accent/30 blur-3xl animate-pulse-glow" />
      <div className="pointer-events-none absolute -bottom-32 -right-20 h-[420px] w-[420px] rounded-full bg-primary/40 blur-3xl animate-pulse-glow" />

      {/* Nav */}
      <header className="relative z-10 mx-auto flex max-w-7xl items-center justify-between px-6 py-5">
        <div className="flex items-center gap-2.5">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl gradient-accent shadow-lg glow-accent">
            <Flame className="h-5 w-5 text-accent-foreground" />
          </div>
          <div className="leading-tight">
            <p className="text-sm font-bold tracking-tight">PetroRwanda</p>
            <p className="text-[10px] uppercase tracking-[0.2em] text-muted-foreground">FSMS</p>
          </div>
        </div>
        <nav className="hidden items-center gap-8 md:flex">
          <a href="#features" className="text-sm text-muted-foreground transition hover:text-foreground">Features</a>
          <a href="#stats" className="text-sm text-muted-foreground transition hover:text-foreground">Network</a>
          <a href="#cta" className="text-sm text-muted-foreground transition hover:text-foreground">Get started</a>
        </nav>
        <div className="flex items-center gap-2">
          <Button variant="ghost" size="icon" onClick={toggle} aria-label="Toggle theme">
            {theme === "dark" ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
          </Button>
          <Button asChild className="gradient-accent text-accent-foreground shadow-md hover:opacity-90">
            <Link to="/dashboard">Open Dashboard <ArrowRight className="ml-1 h-4 w-4" /></Link>
          </Button>
        </div>
      </header>

      {/* Hero */}
      <section className="relative z-10 mx-auto max-w-7xl px-6 pt-12 pb-20 md:pt-20 md:pb-28">
        <div className="mx-auto max-w-3xl text-center">
          <span className="inline-flex items-center gap-2 rounded-full border border-accent/30 bg-accent/10 px-4 py-1.5 text-xs font-medium text-accent backdrop-blur">
            <Sparkles className="h-3.5 w-3.5" />
            Built for Rwanda's energy infrastructure
          </span>
          <h1 className="mt-6 text-5xl font-extrabold leading-[1.05] tracking-tight md:text-7xl">
            Fuel operations,
            <br />
            <span className="text-gradient">refined to the litre.</span>
          </h1>
          <p className="mx-auto mt-6 max-w-2xl text-base text-muted-foreground md:text-lg">
            PetroRwanda FSMS gives station operators a single, beautiful command center for inventory,
            sales, and performance — across every pump, every district, in real time.
          </p>
          <div className="mt-10 flex flex-wrap items-center justify-center gap-3">
            <Button asChild size="lg" className="gradient-accent text-accent-foreground shadow-xl glow-accent hover:opacity-90">
              <Link to="/dashboard">
                Launch Dashboard <ArrowRight className="ml-2 h-4 w-4" />
              </Link>
            </Button>
            <Button asChild size="lg" variant="outline" className="backdrop-blur">
              <Link to="/stations">Explore stations</Link>
            </Button>
          </div>
          <div className="mt-8 flex flex-wrap items-center justify-center gap-x-6 gap-y-2 text-xs text-muted-foreground">
            {["No setup required", "Real-time sync", "Multi-station ready"].map((t) => (
              <span key={t} className="inline-flex items-center gap-1.5">
                <CheckCircle2 className="h-3.5 w-3.5 text-success" /> {t}
              </span>
            ))}
          </div>
        </div>

        {/* Hero preview card */}
        <div className="relative mx-auto mt-16 max-w-5xl">
          <div className="absolute -inset-4 rounded-3xl bg-gradient-to-r from-accent/30 via-primary/30 to-accent/30 blur-2xl opacity-60" />
          <div className="relative glass-card overflow-hidden rounded-3xl p-6 md:p-8">
            <div className="grid grid-cols-2 gap-4 md:grid-cols-4">
              {[
                { label: "Stock", value: "284K L", icon: Fuel, color: "text-chart-1" },
                { label: "Today", value: "RWF 8.1M", icon: TrendingUp, color: "text-chart-2" },
                { label: "Stations", value: "24/26", icon: Building2, color: "text-chart-3" },
                { label: "Uptime", value: "99.9%", icon: ShieldCheck, color: "text-chart-4" },
              ].map((s) => (
                <div key={s.label} className="rounded-2xl border border-border/60 bg-background/40 p-4 backdrop-blur">
                  <s.icon className={`h-5 w-5 ${s.color}`} />
                  <p className="mt-3 text-2xl font-bold tracking-tight">{s.value}</p>
                  <p className="text-xs uppercase tracking-wider text-muted-foreground">{s.label}</p>
                </div>
              ))}
            </div>
            <div className="mt-6 flex h-32 items-end gap-2">
              {[42, 58, 36, 72, 64, 88, 76, 94, 68, 82, 90, 100].map((h, i) => (
                <div
                  key={i}
                  className="flex-1 rounded-t-lg gradient-accent opacity-90 animate-float"
                  style={{ height: `${h}%`, animationDelay: `${i * 0.15}s` }}
                />
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* Features */}
      <section id="features" className="relative z-10 mx-auto max-w-7xl px-6 py-20">
        <div className="mb-12 max-w-2xl">
          <p className="text-sm font-semibold uppercase tracking-widest text-accent">Capabilities</p>
          <h2 className="mt-2 text-3xl font-bold tracking-tight md:text-4xl">Everything you need, nothing you don't.</h2>
        </div>
        <div className="grid grid-cols-1 gap-5 md:grid-cols-2 lg:grid-cols-3">
          {[
            { icon: Fuel, title: "Live Fuel Inventory", desc: "Track every litre across tanks with smart low-stock alerts and supplier-ready delivery logs." },
            { icon: BarChart3, title: "Sales Intelligence", desc: "Filterable transactions, daily summaries, and trend insights that surface what matters." },
            { icon: Building2, title: "Station Network", desc: "Manage stations, managers and operational status from a single map-aware view." },
            { icon: Zap, title: "Lightning Fast", desc: "Built on a modern edge runtime — pages load instantly, even on rural connections." },
            { icon: ShieldCheck, title: "Audit-Ready", desc: "Every transaction signed, timestamped, and exportable as PDF or CSV in one click." },
            { icon: Globe2, title: "Made for Rwanda", desc: "Currency, geography and reporting calibrated to Rwandan operations from day one." },
          ].map((f) => (
            <div key={f.title} className="group glass-card relative overflow-hidden rounded-2xl p-6 transition hover:-translate-y-1 hover:shadow-xl">
              <div className="absolute -right-10 -top-10 h-32 w-32 rounded-full bg-accent/10 blur-2xl transition group-hover:bg-accent/20" />
              <div className="relative flex h-11 w-11 items-center justify-center rounded-xl gradient-primary shadow-md">
                <f.icon className="h-5 w-5 text-primary-foreground" />
              </div>
              <h3 className="relative mt-5 text-lg font-semibold">{f.title}</h3>
              <p className="relative mt-2 text-sm text-muted-foreground">{f.desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Stats */}
      <section id="stats" className="relative z-10 mx-auto max-w-7xl px-6 py-16">
        <div className="glass-card overflow-hidden rounded-3xl p-8 md:p-12">
          <div className="grid grid-cols-2 gap-8 md:grid-cols-4">
            {[
              { value: "26", label: "Stations" },
              { value: "284K", label: "Litres tracked" },
              { value: "RWF 184M", label: "Revenue / mo" },
              { value: "99.9%", label: "Sync uptime" },
            ].map((s) => (
              <div key={s.label} className="text-center">
                <p className="text-4xl font-extrabold tracking-tight md:text-5xl text-gradient">{s.value}</p>
                <p className="mt-2 text-xs uppercase tracking-widest text-muted-foreground">{s.label}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section id="cta" className="relative z-10 mx-auto max-w-7xl px-6 pb-24 pt-10">
        <div className="relative overflow-hidden rounded-3xl gradient-hero p-10 text-center shadow-2xl md:p-16">
          <div className="absolute inset-0 bg-[radial-gradient(circle_at_top_left,_rgba(255,255,255,0.2),_transparent_50%)]" />
          <div className="relative">
            <h2 className="text-3xl font-extrabold tracking-tight text-white md:text-5xl">
              Ready to run your fuel network?
            </h2>
            <p className="mx-auto mt-4 max-w-xl text-white/80">
              Step into the dashboard and see your operations come to life.
            </p>
            <Button asChild size="lg" className="mt-8 bg-white text-primary shadow-xl hover:bg-white/90">
              <Link to="/dashboard">Launch Dashboard <ArrowRight className="ml-2 h-4 w-4" /></Link>
            </Button>
          </div>
        </div>
      </section>

      <footer className="relative z-10 border-t border-border/60 py-8 text-center text-xs text-muted-foreground">
        © 2026 PetroRwanda FSMS · Kigali, Rwanda
      </footer>
    </div>
  );
}
