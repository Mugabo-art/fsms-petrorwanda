import { createFileRoute } from "@tanstack/react-router";
import { useState, useEffect } from "react";
import { Topbar } from "@/components/topbar";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { Package, Plus, Pencil } from "lucide-react";
import { toast } from "sonner";
import api from "@/lib/api";

export const Route = createFileRoute("/suppliers")({
  head: () => ({ meta: [{ title: "Suppliers — PetroRwanda FSMS" }] }),
  component: Suppliers,
});

function Suppliers() {
  const [suppliers, setSuppliers] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({ companyName: "", contactPerson: "", phone: "", fuelTypes: "" });

  const fetchSuppliers = async () => {
    try {
      const res = await api.get("/stations/suppliers");
      setSuppliers(res.data);
    } catch {
      toast.error("Failed to load suppliers.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchSuppliers(); }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.post("/stations/suppliers", form);
      toast.success("Supplier added successfully.");
      setOpen(false);
      setForm({ companyName: "", contactPerson: "", phone: "", fuelTypes: "" });
      fetchSuppliers();
    } catch {
      toast.error("Failed to add supplier.");
    }
  };

  return (
    <>
      <Topbar title="Suppliers" subtitle="Manage registered fuel suppliers" />
      <main className="space-y-6 p-4 md:p-6">
        <div className="flex items-center justify-between">
          <p className="text-sm text-muted-foreground">{suppliers.length} supplier{suppliers.length !== 1 ? "s" : ""} registered</p>
          <Dialog open={open} onOpenChange={setOpen}>
            <DialogTrigger asChild>
              <Button className="gradient-accent text-accent-foreground hover:opacity-90">
                <Plus className="mr-2 h-4 w-4" /> Add Supplier
              </Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle>Add a New Supplier</DialogTitle>
                <DialogDescription>Register a new fuel supplier.</DialogDescription>
              </DialogHeader>
              <form className="grid gap-4 py-2" onSubmit={handleSubmit}>
                <div className="grid gap-2"><Label>Company Name</Label><Input required value={form.companyName} onChange={e => setForm(f => ({ ...f, companyName: e.target.value }))} placeholder="e.g. KivuPetro Ltd" /></div>
                <div className="grid gap-2"><Label>Contact Person</Label><Input value={form.contactPerson} onChange={e => setForm(f => ({ ...f, contactPerson: e.target.value }))} placeholder="e.g. Jean Habimana" /></div>
                <div className="grid gap-2"><Label>Phone</Label><Input value={form.phone} onChange={e => setForm(f => ({ ...f, phone: e.target.value }))} placeholder="e.g. +250 788 000 000" /></div>
                <div className="grid gap-2"><Label>Fuel Types</Label><Input value={form.fuelTypes} onChange={e => setForm(f => ({ ...f, fuelTypes: e.target.value }))} placeholder="e.g. Petrol, Diesel" /></div>
                <DialogFooter>
                  <Button type="submit" className="gradient-accent text-accent-foreground">Add Supplier</Button>
                </DialogFooter>
              </form>
            </DialogContent>
          </Dialog>
        </div>

        {loading ? (
          <p className="text-sm text-muted-foreground">Loading…</p>
        ) : suppliers.length === 0 ? (
          <p className="text-sm text-muted-foreground">No suppliers registered yet.</p>
        ) : (
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {suppliers.map((sup) => (
              <Card key={sup.id} className="glass-card group transition hover:-translate-y-0.5 hover:shadow-lg">
                <CardContent className="p-5">
                  <div className="flex items-start justify-between">
                    <div className="flex h-10 w-10 items-center justify-center rounded-xl gradient-accent shadow-md">
                      <Package className="h-5 w-5 text-accent-foreground" />
                    </div>
                    <Button variant="ghost" size="icon" className="h-7 w-7 opacity-0 transition group-hover:opacity-100">
                      <Pencil className="h-3.5 w-3.5" />
                    </Button>
                  </div>
                  <h3 className="mt-4 text-base font-semibold">{sup.companyName}</h3>
                  <p className="mt-1 text-xs text-muted-foreground">{sup.contactPerson} · {sup.phone}</p>
                  <p className="mt-1 text-xs text-muted-foreground">{sup.fuelTypes}</p>
                </CardContent>
              </Card>
            ))}
          </div>
        )}
      </main>
    </>
  );
}
