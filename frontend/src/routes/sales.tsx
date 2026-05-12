import { createFileRoute } from "@tanstack/react-router";
import { useMemo, useState } from "react";
import { Topbar } from "@/components/topbar";
import { StatusBadge } from "@/components/status-badge";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Sheet, SheetContent, SheetDescription, SheetFooter, SheetHeader, SheetTitle, SheetTrigger } from "@/components/ui/sheet";
import { Label } from "@/components/ui/label";
import { Plus, ChevronLeft, ChevronRight, Search } from "lucide-react";
import { toast } from "sonner";
import { useEffect } from "react";
import api from "@/lib/api";

export const Route = createFileRoute("/sales")({
  head: () => ({ meta: [{ title: "Sales & Transactions — PetroRwanda FSMS" }] }),
  component: Sales,
});

// Removed static mock data

function Sales() {
  const [q, setQ] = useState("");
  const [fuelFilter, setFuelFilter] = useState("all");
  const [page, setPage] = useState(1);
  const perPage = 8;
  
  const [sales, setSales] = useState<any[]>([]);
  const [fuels, setFuels] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [open, setOpen] = useState(false);

  // Form State
  const [selectedFuelId, setSelectedFuelId] = useState("");
  const [quantity, setQuantity] = useState("");
  const [paymentMethod, setPaymentMethod] = useState("Cash");

  const fetchData = async () => {
    try {
      const [salesRes, fuelsRes] = await Promise.all([
        api.get('/sales'),
        api.get('/fuels')
      ]);
      // Sort sales by date descending (assuming saleDate exists)
      const sortedSales = salesRes.data.sort((a: any, b: any) => 
        new Date(b.saleDate).getTime() - new Date(a.saleDate).getTime()
      );
      setSales(sortedSales);
      setFuels(fuelsRes.data);
    } catch (error) {
      console.error("Error fetching data:", error);
      toast.error("Failed to load sales data");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleRecordSale = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedFuelId || !quantity) return;

    try {
      await api.post('/sales', {
        fuelId: parseInt(selectedFuelId),
        employeeId: 1, // Mock employee ID for now
        quantityLiters: parseFloat(quantity),
        paymentMethod: paymentMethod
      });
      toast.success("Sale recorded successfully");
      setOpen(false);
      setQuantity("");
      setSelectedFuelId("");
      fetchData(); // Refresh table
    } catch (error: any) {
      console.error("Error recording sale:", error);
      toast.error(error.response?.data || "Failed to record sale (check stock levels)");
    }
  };

  const filtered = useMemo(() => sales.filter((r) =>
    (fuelFilter === "all" || r.fuelName === fuelFilter) &&
    (q === "" || r.id.toString().includes(q) || r.paymentMethod.toLowerCase().includes(q.toLowerCase()))
  ), [sales, q, fuelFilter]);

  const pages = Math.max(1, Math.ceil(filtered.length / perPage));
  const view = filtered.slice((page - 1) * perPage, page * perPage);

  return (
    <>
      <Topbar title="Sales & Transactions" subtitle="Track every fuel sale across the network" />
      <main className="space-y-6 p-4 md:p-6">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          {[
            { label: "Total Sales Count", value: sales.length, sub: "All time" },
            { label: "Total Value", value: `RWF ${(sales.reduce((acc, s) => acc + s.totalAmount, 0) / 1000000).toFixed(1)}M`, sub: "All time revenue" },
            { label: "Avg Transaction", value: `RWF ${sales.length ? Math.round(sales.reduce((acc, s) => acc + s.totalAmount, 0) / sales.length).toLocaleString() : 0}`, sub: "Per sale" },
          ].map((s) => (
            <Card key={s.label} className="glass-card">
              <CardContent className="p-5">
                <p className="text-xs uppercase tracking-wider text-muted-foreground">{s.label}</p>
                <p className="mt-2 text-2xl font-bold">{s.value}</p>
                <p className="mt-1 text-xs text-muted-foreground">{s.sub}</p>
              </CardContent>
            </Card>
          ))}
        </div>

        <Card className="glass-card">
          <CardContent className="space-y-4 p-5">
            <div className="flex flex-wrap items-center gap-3">
              <div className="relative flex-1 min-w-[200px]">
                <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                <Input value={q} onChange={(e) => { setQ(e.target.value); setPage(1); }} placeholder="Search station or ID…" className="pl-9" />
              </div>
              <Select value={fuelFilter} onValueChange={(v) => { setFuelFilter(v); setPage(1); }}>
                <SelectTrigger className="w-44"><SelectValue /></SelectTrigger>
                <SelectContent>
                  <SelectItem value="all">All fuel types</SelectItem>
                  <SelectItem value="Petrol">Petrol</SelectItem>
                  <SelectItem value="Diesel">Diesel</SelectItem>
                  <SelectItem value="Kerosene">Kerosene</SelectItem>
                </SelectContent>
              </Select>
              <Sheet open={open} onOpenChange={setOpen}>
                <SheetTrigger asChild>
                  <Button className="gradient-accent text-accent-foreground hover:opacity-90 ml-auto">
                    <Plus className="mr-2 h-4 w-4" /> Record Sale
                  </Button>
                </SheetTrigger>
                <SheetContent>
                  <SheetHeader>
                    <SheetTitle>Record New Sale</SheetTitle>
                    <SheetDescription>Log a fuel transaction into the system.</SheetDescription>
                  </SheetHeader>
                  <form className="grid gap-4 py-4" onSubmit={handleRecordSale}>
                    <div className="grid gap-2">
                      <Label>Fuel Type</Label>
                      <select 
                        className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background file:border-0 file:bg-transparent file:text-sm file:font-medium placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
                        value={selectedFuelId}
                        onChange={(e) => setSelectedFuelId(e.target.value)}
                        required
                      >
                        <option value="">Select fuel type...</option>
                        {fuels.map(f => (
                          <option key={f.id} value={f.id}>{f.name}</option>
                        ))}
                      </select>
                    </div>
                    <div className="grid gap-2">
                      <Label>Quantity (Litres)</Label>
                      <Input 
                        type="number" 
                        placeholder="0" 
                        value={quantity}
                        onChange={(e) => setQuantity(e.target.value)}
                        required
                        min="0.1"
                        step="0.1"
                      />
                    </div>
                    <div className="grid gap-2">
                      <Label>Payment Method</Label>
                      <select 
                        className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background file:border-0 file:bg-transparent file:text-sm file:font-medium placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
                        value={paymentMethod}
                        onChange={(e) => setPaymentMethod(e.target.value)}
                        required
                      >
                        <option value="Cash">Cash</option>
                        <option value="Card">Card</option>
                        <option value="MoMo">Mobile Money</option>
                      </select>
                    </div>
                    <SheetFooter>
                      <Button type="submit" className="gradient-accent text-accent-foreground">Complete Sale</Button>
                    </SheetFooter>
                  </form>
                </SheetContent>
              </Sheet>
            </div>

            <div className="overflow-x-auto rounded-xl border border-border">
              <table className="w-full text-sm">
                <thead>
                  <tr className="border-b border-border bg-muted/40 text-left text-xs uppercase tracking-wider text-muted-foreground">
                    <th className="px-4 py-3 font-medium">Date</th>
                    <th className="px-4 py-3 font-medium">ID</th>
                    <th className="px-4 py-3 font-medium">Station</th>
                    <th className="px-4 py-3 font-medium">Fuel</th>
                    <th className="px-4 py-3 font-medium text-right">Quantity</th>
                    <th className="px-4 py-3 font-medium text-right">Amount</th>
                  </tr>
                </thead>
                <tbody>
                  {loading ? (
                    <tr><td colSpan={6} className="px-4 py-12 text-center text-sm text-muted-foreground">Loading live sales data...</td></tr>
                  ) : view.map((r) => (
                    <tr key={r.id} className="border-b border-border/60 last:border-0 hover:bg-muted/30">
                      <td className="px-4 py-3 text-muted-foreground">{r.saleDate}</td>
                      <td className="px-4 py-3 font-mono text-xs">TX-{r.id}</td>
                      <td className="px-4 py-3">HQ Branch</td>
                      <td className="px-4 py-3"><StatusBadge status="neutral">{r.fuelName}</StatusBadge></td>
                      <td className="px-4 py-3 text-right tabular-nums">{r.quantityLiters} L</td>
                      <td className="px-4 py-3 text-right font-semibold tabular-nums">RWF {r.totalAmount.toLocaleString()}</td>
                    </tr>
                  ))}
                  {!loading && view.length === 0 && (
                    <tr><td colSpan={6} className="px-4 py-12 text-center text-sm text-muted-foreground">No transactions match your filters.</td></tr>
                  )}
                </tbody>
              </table>
            </div>

            <div className="flex items-center justify-between text-xs text-muted-foreground">
              <span>Showing {(view.length === 0 ? 0 : (page - 1) * perPage + 1)}–{(page - 1) * perPage + view.length} of {filtered.length}</span>
              <div className="flex items-center gap-2">
                <Button variant="outline" size="icon" disabled={page === 1} onClick={() => setPage(p => Math.max(1, p - 1))}><ChevronLeft className="h-4 w-4" /></Button>
                <span className="tabular-nums">Page {page} / {pages}</span>
                <Button variant="outline" size="icon" disabled={page === pages} onClick={() => setPage(p => Math.min(pages, p + 1))}><ChevronRight className="h-4 w-4" /></Button>
              </div>
            </div>
          </CardContent>
        </Card>
      </main>
    </>
  );
}
