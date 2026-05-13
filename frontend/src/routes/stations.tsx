import { createFileRoute } from "@tanstack/react-router";
import { useState, useEffect } from "react";
import { Topbar } from "@/components/topbar";
import { StatusBadge } from "@/components/status-badge";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { MapPin, Plus, Pencil, User, Package } from "lucide-react";
import { toast } from "sonner";
import api from "@/lib/api";

export const Route = createFileRoute("/stations")({
  head: () => ({ meta: [{ title: "Station Management — PetroRwanda FSMS" }] }),
  component: Stations,
});

function Stations() {
  const [open, setOpen] = useState(false);
  const [employees, setEmployees] = useState<any[]>([]);
  const [suppliers, setSuppliers] = useState<any[]>([]);
  const [summary, setSummary] = useState<any>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [empRes, supRes, sumRes] = await Promise.all([
          api.get("/stations/employees"),
          api.get("/stations/suppliers"),
          api.get("/stations/summary"),
        ]);
        setEmployees(empRes.data);
        setSuppliers(supRes.data);
        setSummary(sumRes.data);
      } catch (error) {
        console.error("Failed to fetch station data:", error);
        toast.error("Failed to load station data.");
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  return (
    <>
      <Topbar title="Station Management" subtitle="Manage stations, managers and operational status" />
      <main className="space-y-6 p-4 md:p-6">

        {/* Station Summary Card */}
        {summary && (
          <Card className="glass-card">
            <CardContent className="p-5 flex flex-wrap gap-6 items-center">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl gradient-primary shadow-md">
                <MapPin className="h-5 w-5 text-primary-foreground" />
              </div>
              <div>
                <p className="text-base font-semibold">{summary.stationName}</p>
                <p className="text-xs text-muted-foreground">{summary.location}</p>
              </div>
              <StatusBadge status={summary.status === "active" ? "good" : "critical"}>
                {summary.status === "active" ? "Active" : "Inactive"}
              </StatusBadge>
              <div className="ml-auto flex gap-6 text-sm">
                <div className="text-center">
                  <p className="text-2xl font-bold">{summary.activeEmployees}</p>
                  <p className="text-xs text-muted-foreground">Employees</p>
                </div>
                <div className="text-center">
                  <p className="text-2xl font-bold">{summary.registeredSuppliers}</p>
                  <p className="text-xs text-muted-foreground">Suppliers</p>
                </div>
              </div>
            </CardContent>
          </Card>
        )}

        {/* Employees */}
        <div>
          <div className="flex flex-wrap items-center justify-between gap-3 mb-3">
            <h2 className="text-sm font-semibold uppercase tracking-wider text-muted-foreground">Active Employees</h2>
            <Dialog open={open} onOpenChange={setOpen}>
              <DialogTrigger asChild>
                <Button className="gradient-accent text-accent-foreground hover:opacity-90">
                  <Plus className="mr-2 h-4 w-4" /> Add Employee
                </Button>
              </DialogTrigger>
              <DialogContent>
                <DialogHeader>
                  <DialogTitle>Add a New Employee</DialogTitle>
                  <DialogDescription>Register a new station employee.</DialogDescription>
                </DialogHeader>
                <form className="grid gap-4 py-2" onSubmit={(e) => { e.preventDefault(); toast.success("Employee added"); setOpen(false); }}>
                  <div className="grid gap-2"><Label>First Name</Label><Input placeholder="e.g. Jean" /></div>
                  <div className="grid gap-2"><Label>Last Name</Label><Input placeholder="e.g. Habimana" /></div>
                  <div className="grid gap-2"><Label>Role</Label><Input placeholder="e.g. Pump Attendant" /></div>
                  <DialogFooter>
                    <Button type="submit" className="gradient-accent text-accent-foreground">Add Employee</Button>
                  </DialogFooter>
                </form>
              </DialogContent>
            </Dialog>
          </div>

          {loading ? (
            <p className="text-sm text-muted-foreground">Loading…</p>
          ) : (
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
              {employees.map((emp) => (
                <Card key={emp.id} className="glass-card group transition hover:-translate-y-0.5 hover:shadow-lg">
                  <CardContent className="p-5">
                    <div className="flex items-start justify-between">
                      <div className="flex h-10 w-10 items-center justify-center rounded-xl gradient-primary shadow-md">
                        <User className="h-5 w-5 text-primary-foreground" />
                      </div>
                      <StatusBadge status="good">Active</StatusBadge>
                    </div>
                    <h3 className="mt-4 text-base font-semibold">{emp.firstName} {emp.lastName}</h3>
                    <p className="mt-1 text-xs text-muted-foreground">{emp.role}</p>
                    <p className="mt-1 text-xs text-muted-foreground">RWF {emp.salary?.toLocaleString()}/mo</p>
                  </CardContent>
                </Card>
              ))}
            </div>
          )}
        </div>

        {/* Suppliers */}
        <div>
          <h2 className="text-sm font-semibold uppercase tracking-wider text-muted-foreground mb-3">Registered Suppliers</h2>
          {loading ? (
            <p className="text-sm text-muted-foreground">Loading…</p>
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
        </div>

      </main>
    </>
  );
}
