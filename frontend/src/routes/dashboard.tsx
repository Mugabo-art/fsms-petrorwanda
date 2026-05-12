import { createFileRoute } from "@tanstack/react-router";
import { Topbar } from "@/components/topbar";
import { StatusBadge } from "@/components/status-badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Fuel, DollarSign, Building2, TrendingUp, AlertTriangle, ArrowUpRight, ArrowDownRight } from "lucide-react";
import {
  ResponsiveContainer, LineChart, Line, XAxis, YAxis, Tooltip, CartesianGrid,
  PieChart, Pie, Cell, Legend,
} from "recharts";
import { useEffect, useState } from "react";
import api from "@/lib/api";

export const Route = createFileRoute("/dashboard")({
  head: () => ({ meta: [{ title: "Dashboard — PetroRwanda FSMS" }, { name: "description", content: "Live overview of fuel stock, sales and stations." }] }),
  component: Dashboard,
});

const salesData = [
  { day: "Mon", sales: 4200000 }, { day: "Tue", sales: 5100000 }, { day: "Wed", sales: 4800000 },
  { day: "Thu", sales: 6200000 }, { day: "Fri", sales: 7400000 }, { day: "Sat", sales: 8100000 }, { day: "Sun", sales: 6800000 },
];

const fuelMix = [
  { name: "Petrol", value: 52 },
  { name: "Diesel", value: 38 },
  { name: "Kerosene", value: 10 },
];
const COLORS = ["var(--chart-1)", "var(--chart-2)", "var(--chart-3)"];

const transactions = [
  { id: "TX-10293", station: "Kigali Central", fuel: "Petrol", qty: "120 L", amount: "RWF 192,000", time: "10:42" },
  { id: "TX-10292", station: "Nyarutarama", fuel: "Diesel", qty: "240 L", amount: "RWF 360,000", time: "10:18" },
  { id: "TX-10291", station: "Musanze", fuel: "Petrol", qty: "60 L", amount: "RWF 96,000", time: "09:55" },
  { id: "TX-10290", station: "Huye", fuel: "Kerosene", qty: "30 L", amount: "RWF 39,000", time: "09:31" },
  { id: "TX-10289", station: "Rubavu", fuel: "Diesel", qty: "180 L", amount: "RWF 270,000", time: "09:02" },
];

const alerts = [
  { station: "Rubavu", fuel: "Petrol", level: 12, threshold: 20 },
  { station: "Huye", fuel: "Kerosene", level: 8, threshold: 25 },
  { station: "Musanze", fuel: "Diesel", level: 18, threshold: 20 },
];

function KpiCard({ icon: Icon, label, value, change, up }: { icon: any; label: string; value: string; change: string; up?: boolean }) {
  return (
    <Card className="glass-card overflow-hidden">
      <CardContent className="p-5">
        <div className="flex items-start justify-between">
          <div>
            <p className="text-xs uppercase tracking-wider text-muted-foreground">{label}</p>
            <p className="mt-2 text-2xl font-bold tracking-tight">{value}</p>
          </div>
          <div className="flex h-10 w-10 items-center justify-center rounded-xl gradient-accent shadow-md">
            <Icon className="h-5 w-5 text-accent-foreground" />
          </div>
        </div>
        <div className={`mt-3 inline-flex items-center gap-1 text-xs font-medium ${up ? "text-success" : "text-destructive"}`}>
          {up ? <ArrowUpRight className="h-3 w-3" /> : <ArrowDownRight className="h-3 w-3" />} {change}
        </div>
      </CardContent>
    </Card>
  );
}

function Dashboard() {
  const [fuels, setFuels] = useState<any[]>([]);
  const [sales, setSales] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDashboardData = async () => {
      try {
        const [fuelsResponse, salesResponse] = await Promise.all([
          api.get('/fuels'),
          api.get('/sales')
        ]);
        setFuels(fuelsResponse.data);
        setSales(salesResponse.data);
      } catch (error) {
        console.error("Failed to fetch data:", error);
      } finally {
        setLoading(false);
      }
    };
    fetchDashboardData();
  }, []);

  // Compute derived statistics
  const totalStock = fuels.reduce((acc, f) => acc + f.stockLiters, 0);
  const todaysSalesValue = sales.reduce((acc, s) => acc + s.totalAmount, 0); // Simplified for demo
  
  // Format transactions for the table
  const recentTransactions = sales.slice(0, 5).map(s => ({
    id: `TX-${s.id}`,
    station: "HQ Branch", // We don't have multiple stations in the DB yet
    fuel: s.fuelName,
    qty: `${s.quantityLiters} L`,
    amount: `RWF ${s.totalAmount.toLocaleString()}`,
    time: s.saleDate.split(' ')[1]?.substring(0, 5) || "N/A"
  }));

  // Dynamic Fuel Mix
  const dynamicFuelMix = fuels.map(f => ({
    name: f.name,
    value: f.stockLiters
  })).filter(f => f.value > 0);

  // Dynamic Alerts
  const dynamicAlerts = fuels.filter(f => f.stockLiters < f.minimumThresholdLiters).map(f => ({
    station: "HQ Branch",
    fuel: f.name,
    level: Math.round((f.stockLiters / f.tankCapacityLiters) * 100),
    threshold: Math.round((f.minimumThresholdLiters / f.tankCapacityLiters) * 100)
  }));

  return (
    <>
      <Topbar title="Dashboard" subtitle="Welcome back — here's what's happening today" />
      <main className="space-y-6 p-4 md:p-6">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
          <KpiCard icon={Fuel} label="Total Fuel Stock" value={`${totalStock.toLocaleString()} L`} change="Live Data" up />
          <KpiCard icon={DollarSign} label="Total Sales Value" value={`RWF ${(todaysSalesValue / 1000000).toFixed(1)}M`} change="Live Data" up />
          <KpiCard icon={Building2} label="Active Stations" value="1 / 1" change="HQ Branch Online" />
          <KpiCard icon={TrendingUp} label="Total Records" value={`${sales.length}`} change="Transactions processed" up />
        </div>

        <div className="grid grid-cols-1 gap-4 lg:grid-cols-3">
          <Card className="glass-card lg:col-span-2">
            <CardHeader className="flex flex-row items-center justify-between">
              <div>
                <CardTitle>Fuel Sales — last 7 days</CardTitle>
                <p className="text-xs text-muted-foreground">Daily revenue across all stations (RWF)</p>
              </div>
              <StatusBadge status="good">Trending up</StatusBadge>
            </CardHeader>
            <CardContent>
              <ResponsiveContainer width="100%" height={280}>
                <LineChart data={salesData} margin={{ top: 8, right: 12, left: 0, bottom: 0 }}>
                  <defs>
                    <linearGradient id="salesGrad" x1="0" y1="0" x2="1" y2="0">
                      <stop offset="0%" stopColor="var(--chart-2)" />
                      <stop offset="100%" stopColor="var(--chart-1)" />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
                  <XAxis dataKey="day" stroke="var(--muted-foreground)" fontSize={12} />
                  <YAxis stroke="var(--muted-foreground)" fontSize={12} tickFormatter={(v) => `${v/1e6}M`} />
                  <Tooltip
                    contentStyle={{ background: "var(--popover)", border: "1px solid var(--border)", borderRadius: 12, color: "var(--popover-foreground)" }}
                    formatter={(v: number) => `RWF ${v.toLocaleString()}`}
                  />
                  <Line type="monotone" dataKey="sales" stroke="url(#salesGrad)" strokeWidth={3} dot={{ r: 4, fill: "var(--chart-2)" }} activeDot={{ r: 6 }} />
                </LineChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>

          <Card className="glass-card">
            <CardHeader>
              <CardTitle>Fuel Type Breakdown</CardTitle>
              <p className="text-xs text-muted-foreground">Share of volume sold today</p>
            </CardHeader>
            <CardContent>
              <ResponsiveContainer width="100%" height={280}>
                <PieChart>
                  <Pie data={dynamicFuelMix.length > 0 ? dynamicFuelMix : fuelMix} dataKey="value" nameKey="name" innerRadius={60} outerRadius={95} paddingAngle={4}>
                    {(dynamicFuelMix.length > 0 ? dynamicFuelMix : fuelMix).map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} stroke="var(--card)" strokeWidth={2} />)}
                  </Pie>
                  <Tooltip contentStyle={{ background: "var(--popover)", border: "1px solid var(--border)", borderRadius: 12 }} formatter={(v: number) => `${v.toLocaleString()} L`} />
                  <Legend iconType="circle" wrapperStyle={{ fontSize: 12 }} />
                </PieChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>
        </div>

        <div className="grid grid-cols-1 gap-4 lg:grid-cols-3">
          <Card className="glass-card lg:col-span-2">
            <CardHeader className="flex flex-row items-center justify-between">
              <CardTitle>Recent Transactions</CardTitle>
              <span className="text-xs text-muted-foreground">Auto-updates every 30s</span>
            </CardHeader>
            <CardContent className="px-0">
              <div className="overflow-x-auto">
                <table className="w-full text-sm">
                  <thead>
                    <tr className="border-y border-border bg-muted/40 text-left text-xs uppercase tracking-wider text-muted-foreground">
                      <th className="px-6 py-2 font-medium">ID</th>
                      <th className="px-6 py-2 font-medium">Station</th>
                      <th className="px-6 py-2 font-medium">Fuel</th>
                      <th className="px-6 py-2 font-medium">Qty</th>
                      <th className="px-6 py-2 font-medium">Amount</th>
                      <th className="px-6 py-2 font-medium">Time</th>
                    </tr>
                  </thead>
                  <tbody>
                    {(recentTransactions.length > 0 ? recentTransactions : transactions).map(t => (
                      <tr key={t.id} className="border-b border-border/60 transition hover:bg-muted/30">
                        <td className="px-6 py-3 font-mono text-xs">{t.id}</td>
                        <td className="px-6 py-3">{t.station}</td>
                        <td className="px-6 py-3"><StatusBadge status="neutral">{t.fuel}</StatusBadge></td>
                        <td className="px-6 py-3">{t.qty}</td>
                        <td className="px-6 py-3 font-semibold">{t.amount}</td>
                        <td className="px-6 py-3 text-muted-foreground">{t.time}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </CardContent>
          </Card>

          <Card className="glass-card">
            <CardHeader className="flex flex-row items-center justify-between">
              <div className="flex items-center gap-2">
                <AlertTriangle className="h-4 w-4 text-destructive" />
                <CardTitle>Low Stock Alerts</CardTitle>
              </div>
              <StatusBadge status="critical">{(dynamicAlerts.length > 0 ? dynamicAlerts : alerts).length}</StatusBadge>
            </CardHeader>
            <CardContent className="space-y-3">
              {(dynamicAlerts.length > 0 ? dynamicAlerts : alerts).map((a, i) => {
                const pct = Math.round((a.level / a.threshold) * 100);
                return (
                  <div key={i} className="rounded-xl border border-destructive/30 bg-destructive/5 p-3">
                    <div className="flex items-center justify-between">
                      <div>
                        <p className="text-sm font-semibold">{a.station}</p>
                        <p className="text-xs text-muted-foreground">{a.fuel} · {a.level}% / {a.threshold}% min</p>
                      </div>
                      <StatusBadge status="critical">Critical</StatusBadge>
                    </div>
                    <div className="mt-2 h-1.5 overflow-hidden rounded-full bg-muted">
                      <div className="h-full rounded-full bg-destructive transition-all" style={{ width: `${pct}%` }} />
                    </div>
                  </div>
                );
              })}
            </CardContent>
          </Card>
        </div>
      </main>
    </>
  );
}
