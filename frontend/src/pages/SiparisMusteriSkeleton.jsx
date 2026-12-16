import "./SiparisMusteriSkeleton.scss";

const SiparisMusteriSkeleton = () => {
  // Create 5 skeleton rows to simulate loading
  const skeletonRows = Array.from({ length: 5 }, (_, index) => index);

  return (
    <div className="siparis-musteri-skeleton-container">
      <div className="siparis-musteri-skeleton-header">
        <div className="siparis-musteri-skeleton-title"></div>
      </div>

      <hr className="siparis-musteri-skeleton-divider" />

      <div className="siparis-musteri-skeleton-content">
        <table className="siparis-musteri-skeleton-table">
          <thead className="siparis-musteri-skeleton-table-header">
            <tr className="siparis-musteri-skeleton-table-row">
              <th className="siparis-musteri-skeleton-table-cell">
                <div className="siparis-musteri-skeleton-header-item"></div>
              </th>
              <th className="siparis-musteri-skeleton-table-cell">
                <div className="siparis-musteri-skeleton-header-item"></div>
              </th>
              <th className="siparis-musteri-skeleton-table-cell">
                <div className="siparis-musteri-skeleton-header-item"></div>
              </th>
              <th className="siparis-musteri-skeleton-table-cell">
                <div className="siparis-musteri-skeleton-header-item"></div>
              </th>
              <th className="siparis-musteri-skeleton-table-cell">
                <div className="siparis-musteri-skeleton-header-item"></div>
              </th>
            </tr>
          </thead>
          <tbody className="siparis-musteri-skeleton-table-body">
            {skeletonRows.map((index) => (
              <tr key={index} className="siparis-musteri-skeleton-table-row">
                <td className="siparis-musteri-skeleton-table-cell">
                  <div className="siparis-musteri-skeleton-item siparis-musteri-skeleton-order-code"></div>
                </td>
                <td className="siparis-musteri-skeleton-table-cell">
                  <div className="siparis-musteri-skeleton-item siparis-musteri-skeleton-price"></div>
                </td>
                <td className="siparis-musteri-skeleton-table-cell">
                  <div className="siparis-musteri-skeleton-item siparis-musteri-skeleton-status"></div>
                </td>
                <td className="siparis-musteri-skeleton-table-cell">
                  <div className="siparis-musteri-skeleton-item siparis-musteri-skeleton-date"></div>
                </td>
                <td className="siparis-musteri-skeleton-table-cell">
                  <div className="siparis-musteri-skeleton-item siparis-musteri-skeleton-button"></div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default SiparisMusteriSkeleton;
