import { useParams } from "react-router-dom";

const names = {
  personal: "Personal Tracker",
  health: "Mother's Health Tracker",
  tax: "Tax Tracker",
  grocery: "Grocery Tracker",
  leave: "Leave Planner",
};

export default function PlaceholderPage({ title, copy }) {
  const { id } = useParams();
  const heading = id ? names[id] || title : title;
  return (
    <section className="plain-page">
      <div className="pagehead">
        <div>
          <h2>{heading}</h2>
          <p>{copy}</p>
        </div>
      </div>
      <div className="stub">This screen is ready for the next Vickyshub update.</div>
    </section>
  );
}
