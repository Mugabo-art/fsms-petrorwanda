import { createFileRoute } from "@tanstack/react-router";
import { useState, useEffect } from "react";
import { format } from "date-fns";
import { Topbar } from "@/components/topbar";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Calendar } from "@/components/ui/calendar";
import { Popover, PopoverContent, PopoverTrigger } from "@/components/ui/popover";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Calendar as CalendarIcon, Download, FileText } from "lucide-react";
import { cn } from "@/lib/utils";
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip } from "recharts";
import { toast } from "sonner";
import api from "@/lib/api";

export const Route = createFileRoute("/reports")({
  head: () => ({ meta: [{ title: "Reports — PetroRwanda FSMS" }] }),
  component: Reports,
});

function Reports() {
  const [from, setFrom] = useState<Date | undefined>(new Date(2026, 4, 1));
  const [to, setTo] = useState<Date | undefined>(new Date(2026, 4, 12));
  const [type, setType] = useState("sales");
  const [sales, setSales] = useState<any[]>([]);
  const [loadingData, setLoadingData] = useState(true);

  useEffect(() => {
    api.get("/sales")
      .then((res) => setSales(res.data))
      .catch(() => toast.error("Failed to load sales data"))
      .finally(() => setLoadingData(false));
  }, []);

  // Aggregate sales by fuel name for the chart
  const chartData = Object.values(
    sales.reduce((acc: any, s: any) => {
      if (!acc[s.fuelName]) acc[s.fuelName] = { name: s.fuelName, value: 0 };
      acc[s.fuelName].value += s.totalAmount / 1_000_000;
      return acc;
    }, {})
  ) as { name: string; value: number }[];

  const handleCsvExport = async () => {
    try {
      const response = await api.get("/reports/sales/csv", {
        responseType: "blob",
      });

      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", "sales_report.csv");
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);

      toast.success("CSV report downloaded successfully");
    } catch (error) {
      console.error("Failed to download CSV:", error);
      toast.error("Failed to download CSV report");
    }
  };

  const handlePdfExport = async () => {
    try {
      const response = await api.get("/reports/sales/pdf", {
        responseType: "blob",
      });

      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", "sales_report.pdf");
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);

      toast.success("PDF report downloaded successfully");
    } catch (error) {
      console.error("Failed to download PDF:", error);
      toast.error("Failed to download PDF report");
    }
  };

  return (
    <>
      <Topbar title="Reports" subtitle="Generate and export operational reports" />
      <main className="space-y-6 p-4 md:p-6">
        <Card className="glass-card">
          <CardContent className="p-5">
            <div className="grid gap-3 md:grid-cols-[1fr_1fr_1fr_auto_auto]">
              <Popover>
                <PopoverTrigger asChild>
                  <Button variant="outline" className={cn("justify-start font-normal", !from && "text-muted-foreground")}>
                    <CalendarIcon className="mr-2 h-4 w-4" />
                    {from ? format(from, "MMM dd, yyyy") : "From date"}
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-auto p-0" align="start">
                  <Calendar mode="single" selected={from} onSelect={setFrom} initialFocus className={cn("p-3 pointer-events-auto")} />
                </PopoverContent>
              </Popover>
              <Popover>
                <PopoverTrigger asChild>
                  <Button variant="outline" className={cn("justify-start font-normal", !to && "text-muted-foreground")}>
                    <CalendarIcon className="mr-2 h-4 w-4" />
                    {to ? format(to, "MMM dd, yyyy") : "To date"}
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-auto p-0" align="start">
                  <Calendar mode="single" selected={to} onSelect={setTo} initialFocus className={cn("p-3 pointer-events-auto")} />
                </PopoverContent>
              </Popover>
              <Select value={type} onValueChange={setType}>
                <SelectTrigger><SelectValue /></SelectTrigger>
                <SelectContent>
                  <SelectItem value="sales">Sales Report</SelectItem>
                  <SelectItem value="stock">Stock Report</SelectItem>
                  <SelectItem value="performance">Station Performance</SelectItem>
                </SelectContent>
              </Select>
              <Button variant="outline" onClick={handleCsvExport}>
                <Download className="mr-2 h-4 w-4" /> CSV
              </Button>
              <Button className="gradient-accent text-accent-foreground hover:opacity-90" onClick={handlePdfExport}>
                <FileText className="mr-2 h-4 w-4" /> PDF
              </Button>
            </div>
          </CardContent>
        </Card>

        <div className="grid grid-cols-1 gap-4 lg:grid-cols-5">
          <Card className="glass-card lg:col-span-3">
            <CardHeader>
              <CardTitle className="capitalize">{type} — preview</CardTitle>
              <p className="text-xs text-muted-foreground">
                {from && to ? `${format(from, "MMM dd")} → ${format(to, "MMM dd, yyyy")}` : "Select date range"}
              </p>
            </CardHeader>
            <CardContent className="px-0">
              <div className="overflow-x-auto">
                <table className="w-full text-sm">
                  <thead>
                    <tr className="border-y border-border bg-muted/40 text-left text-xs uppercase tracking-wider text-muted-foreground">
                      <th className="px-6 py-2 font-medium">#</th>
                      <th className="px-6 py-2 font-medium">Fuel</th>
                      <th className="px-6 py-2 font-medium">Employee</th>
                      <th className="px-6 py-2 font-medium text-right">Litres</th>
                      <th className="px-6 py-2 font-medium text-right">Revenue</th>
                      <th className="px-6 py-2 font-medium">Payment</th>
                      <th className="px-6 py-2 font-medium">Date</th>
                    </tr>
                  </thead>
                  <tbody>
                    {loadingData ? (
                      <tr><td colSpan={7} className="px-6 py-8 text-center text-muted-foreground">Loading…</td></tr>
                    ) : sales.length === 0 ? (
                      <tr><td colSpan={7} className="px-6 py-8 text-center text-muted-foreground">No sales recorded yet.</td></tr>
                    ) : sales.slice(0, 10).map((r, i) => (
                      <tr key={r.id} className="border-b border-border/60 last:border-0 hover:bg-muted/30">
                        <td className="px-6 py-3 text-muted-foreground">{i + 1}</td>
                        <td className="px-6 py-3 font-medium">{r.fuelName}</td>
                        <td className="px-6 py-3">{r.employeeName}</td>
                        <td className="px-6 py-3 text-right tabular-nums">{r.quantityLiters}</td>
                        <td className="px-6 py-3 text-right font-semibold tabular-nums">RWF {r.totalAmount.toLocaleString()}</td>
                        <td className="px-6 py-3">{r.paymentMethod}</td>
                        <td className="px-6 py-3 text-muted-foreground">{r.saleDate}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </CardContent>
          </Card>

          <Card className="glass-card lg:col-span-2">
            <CardHeader>
              <CardTitle>Visual preview</CardTitle>
              <p className="text-xs text-muted-foreground">Revenue per station (RWF M)</p>
            </CardHeader>
            <CardContent>
              <ResponsiveContainer width="100%" height={320}>
                <BarChart data={chartData} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
                  <XAxis dataKey="name" stroke="var(--muted-foreground)" fontSize={11} angle={-25} textAnchor="end" height={60} />
                  <YAxis stroke="var(--muted-foreground)" fontSize={12} tickFormatter={(v) => `${v.toFixed(1)}M`} />
                  <Tooltip contentStyle={{ background: "var(--popover)", border: "1px solid var(--border)", borderRadius: 12 }} formatter={(v: number) => `RWF ${v.toFixed(2)}M`} />
                  <Bar dataKey="value" fill="var(--chart-2)" radius={[8, 8, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>
        </div>
      </main>
    </>
  );
}
