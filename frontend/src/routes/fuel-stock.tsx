import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";
import { Topbar } from "@/components/topbar";
import { StatusBadge } from "@/components/status-badge";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Sheet, SheetContent, SheetDescription, SheetFooter, SheetHeader, SheetTitle, SheetTrigger } from "@/components/ui/sheet";
import { Plus, Fuel } from "lucide-react";
import { toast } from "sonner";
import { useEffect } from "react";
import api from "@/lib/api";

export const Route = createFileRoute("/fuel-stock")({
  head: () => ({ meta: [{ title: "Fuel Stock — PetroRwanda FSMS" }] }),
  component: FuelStock,
});

// Removed static mock data

function levelStatus(c: number, m: number, cap: number) {
  const pct = (c / cap) * 100;
  if (c < m) return { status: "critical" as const, label: "Critical", bar: "bg-destructive", pct };
  if (c < m * 1.5) return { status: "warning" as const, label: "Low", bar: "bg-warning", pct };
  return { status: "good" as const, label: "Healthy", bar: "bg-success", pct };
}

function FuelStock() {
  const [open, setOpen] = useState(false);
  const [fuels, setFuels] = useState<any[]>([]);
  const [suppliers, setSuppliers] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  // Form state
  const [selectedFuelId, setSelectedFuelId] = useState("");
  const [quantity, setQuantity] = useState("");
  const [selectedSupplier, setSelectedSupplier] = useState("");

  const fetchFuels = async () => {
    try {
      const [fuelsRes, suppliersRes] = await Promise.all([
        api.get('/fuels'),
        api.get('/stations/suppliers')
      ]);
      setFuels(fuelsRes.data);
      setSuppliers(suppliersRes.data);
    } catch (error) {
      console.error("Error fetching data:", error);
      toast.error("Failed to load fuel stock");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchFuels();
  }, []);

  const handleAddStock = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedFuelId || !quantity) return;

    const fuelToUpdate = fuels.find(f => f.id === parseInt(selectedFuelId));
    if (!fuelToUpdate) return;

    try {
      const updatedFuel = {
        ...fuelToUpdate,
        stockLiters: fuelToUpdate.stockLiters + parseFloat(quantity)
      };

      await api.put(`/fuels/${fuelToUpdate.id}`, updatedFuel);
      toast.success(`${quantity}L added to ${fuelToUpdate.name}`);
      setOpen(false);
      setQuantity("");
      setSelectedFuelId("");
      setSelectedSupplier("");
      fetchFuels(); // Refresh data
    } catch (error) {
      console.error("Error updating stock:", error);
      toast.error("Failed to update stock");
    }
  };
  return (
    <>
      <Topbar title="Fuel Stock" subtitle="Real-time inventory across the network" />
      <main className="space-y-6 p-4 md:p-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <Input placeholder="Search fuel type…" className="w-full max-w-xs" />
          <Sheet open={open} onOpenChange={setOpen}>
            <SheetTrigger asChild>
              <Button className="gradient-accent text-accent-foreground hover:opacity-90">
                <Plus className="mr-2 h-4 w-4" /> Add Stock
              </Button>
            </SheetTrigger>
            <SheetContent>
              <SheetHeader>
                <SheetTitle>Add Stock Delivery</SheetTitle>
                <SheetDescription>Log a new fuel delivery into the inventory.</SheetDescription>
              </SheetHeader>
              <form
                className="grid gap-4 py-4"
                onSubmit={handleAddStock}
              >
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
                    min="1"
                  />
                </div>
                <div className="grid gap-2">
                  <Label>Supplier (optional)</Label>
                  <select
                    className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2"
                    value={selectedSupplier}
                    onChange={(e) => setSelectedSupplier(e.target.value)}
                  >
                    <option value="">Select supplier...</option>
                    {suppliers.map(s => (
                      <option key={s.id} value={s.id}>{s.companyName}</option>
                    ))}
                  </select>
                </div>
                <SheetFooter>
                  <Button type="submit" className="gradient-accent text-accent-foreground">Save Delivery</Button>
                </SheetFooter>
              </form>
            </SheetContent>
          </Sheet>
        </div>

        <Card className="glass-card">
          <CardContent className="p-0">
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="border-b border-border bg-muted/40 text-left text-xs uppercase tracking-wider text-muted-foreground">
                    <th className="px-6 py-3 font-medium">Fuel Type</th>
                    <th className="px-6 py-3 font-medium">Current Stock</th>
                    <th className="px-6 py-3 font-medium">Min Threshold</th>
                    <th className="px-6 py-3 font-medium w-1/3">Level</th>
                    <th className="px-6 py-3 font-medium">Status</th>
                  </tr>
                </thead>
                <tbody>
                  {loading ? (
                    <tr><td colSpan={5} className="p-4 text-center">Loading live stock data...</td></tr>
                  ) : fuels.length === 0 ? (
                    <tr><td colSpan={5} className="p-4 text-center">No fuels configured in the system.</td></tr>
                  ) : fuels.map((s) => {
                    const mockCapacity = Math.max(5000, s.stockLiters * 1.5);
                    const l = levelStatus(s.stockLiters, s.reorderLevel, mockCapacity);
                    return (
                      <tr key={s.id} className="border-b border-border/60 last:border-0 hover:bg-muted/30">
                        <td className="px-6 py-4">
                          <div className="flex items-center gap-2">
                            <Fuel className="h-4 w-4 text-accent" />
                            <span className="font-medium">{s.name}</span>
                          </div>
                        </td>
                        <td className="px-6 py-4 font-mono">{s.stockLiters.toLocaleString()} L</td>
                        <td className="px-6 py-4 text-muted-foreground">{s.reorderLevel.toLocaleString()} L</td>
                        <td className="px-6 py-4">
                          <div className="flex items-center gap-3">
                            <div className="h-2 flex-1 overflow-hidden rounded-full bg-muted">
                              <div className={`h-full rounded-full ${l.bar} transition-all`} style={{ width: `${l.pct}%` }} />
                            </div>
                            <span className="w-10 text-xs tabular-nums text-muted-foreground">{Math.round(l.pct)}%</span>
                          </div>
                        </td>
                        <td className="px-6 py-4"><StatusBadge status={l.status}>{l.label}</StatusBadge></td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </CardContent>
        </Card>
      </main>
    </>
  );
}
